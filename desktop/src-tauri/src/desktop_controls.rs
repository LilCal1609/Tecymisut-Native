use std::sync::atomic::{AtomicBool, Ordering};
use tauri::{
    menu::{Menu, MenuItem},
    tray::{MouseButton, MouseButtonState, TrayIconBuilder, TrayIconEvent},
    AppHandle, Emitter, Manager, Runtime,
};

pub static MINIMIZE_TO_TRAY: AtomicBool = AtomicBool::new(true);
pub static QUITTING_APP: AtomicBool = AtomicBool::new(false);

pub fn show_main_window<R: Runtime>(app: &AppHandle<R>) {
    if let Some(w) = app.get_webview_window("main") {
        let _ = w.unminimize();
        let _ = w.show();
        let _ = w.set_focus();
    }
}

pub fn setup_system_tray<R: Runtime>(app: &AppHandle<R>) -> tauri::Result<()> {
    let item_show = MenuItem::with_id(app, "tray_show", "Mở Tecymisut", true, None::<&str>)?;
    let item_play = MenuItem::with_id(app, "tray_toggle", "Phát / Tạm dừng", true, None::<&str>)?;
    let item_next = MenuItem::with_id(app, "tray_next", "Bài tiếp theo", true, None::<&str>)?;
    let item_prev = MenuItem::with_id(app, "tray_prev", "Bài trước đó", true, None::<&str>)?;
    let item_quit = MenuItem::with_id(app, "tray_quit", "Thoát hoàn toàn", true, None::<&str>)?;
    let menu = Menu::with_items(app, &[&item_show, &item_play, &item_next, &item_prev, &item_quit])?;

    let mut builder = TrayIconBuilder::with_id("tecymisut-tray")
        .menu(&menu)
        .tooltip("Tecymisut Music Player")
        .show_menu_on_left_click(false)
        .on_menu_event(|app, event| match event.id.as_ref() {
            "tray_show" => show_main_window(app),
            "tray_toggle" => {
                let _ = app.emit("desktop-media-action", "toggle");
            }
            "tray_next" => {
                let _ = app.emit("desktop-media-action", "next");
            }
            "tray_prev" => {
                let _ = app.emit("desktop-media-action", "prev");
            }
            "tray_quit" => {
                QUITTING_APP.store(true, Ordering::SeqCst);
                set_playback_awake(false);
                let _ = crate::discord_rpc::update_presence(false, None, None, None, None, false, 0, 0);
                app.exit(0);
            }
            _ => {}
        })
        .on_tray_icon_event(|tray, event| {
            if let TrayIconEvent::Click {
                button: MouseButton::Left,
                button_state: MouseButtonState::Up,
                ..
            } = event
            {
                show_main_window(tray.app_handle());
            }
        });

    if let Some(icon) = app.default_window_icon().cloned() {
        builder = builder.icon(icon);
    }
    builder.build(app)?;
    Ok(())
}

/// Đăng ký phím tắt đa phương tiện toàn cục trên Windows (chạy ngay cả khi đang chơi game hoặc ở app khác):
/// - Phím Media bàn phím (Play/Pause, Next, Prev) nếu chưa bị app khác chiếm
/// - Tổ hợp dự phòng toàn cục: Ctrl+Alt+Space (Phát/Dừng), Ctrl+Alt+Right (Tiếp), Ctrl+Alt+Left (Trước)
#[cfg(windows)]
pub fn spawn_global_media_hotkeys<R: Runtime>(app: AppHandle<R>) {
    #[repr(C)]
    struct Point {
        x: i32,
        y: i32,
    }
    #[repr(C)]
    struct Msg {
        hwnd: isize,
        message: u32,
        wparam: usize,
        lparam: isize,
        time: u32,
        pt: Point,
        lprivate: u32,
    }

    #[link(name = "user32")]
    extern "system" {
        fn RegisterHotKey(hwnd: isize, id: i32, fs_modifiers: u32, vk: u32) -> i32;
        fn GetMessageW(lp_msg: *mut Msg, hwnd: isize, w_msg_filter_min: u32, w_msg_filter_max: u32) -> i32;
    }

    const WM_HOTKEY: u32 = 0x0312;
    const MOD_ALT: u32 = 0x0001;
    const MOD_CONTROL: u32 = 0x0002;
    const MOD_NOREPEAT: u32 = 0x4000;
    const VK_SPACE: u32 = 0x20;
    const VK_LEFT: u32 = 0x25;
    const VK_RIGHT: u32 = 0x27;
    const VK_MEDIA_NEXT: u32 = 0xB0;
    const VK_MEDIA_PREV: u32 = 0xB1;
    const VK_MEDIA_PLAY_PAUSE: u32 = 0xB3;

    std::thread::spawn(move || unsafe {
        let _ = RegisterHotKey(0, 1, MOD_CONTROL | MOD_ALT | MOD_NOREPEAT, VK_SPACE);
        let _ = RegisterHotKey(0, 2, MOD_CONTROL | MOD_ALT | MOD_NOREPEAT, VK_RIGHT);
        let _ = RegisterHotKey(0, 3, MOD_CONTROL | MOD_ALT | MOD_NOREPEAT, VK_LEFT);
        let _ = RegisterHotKey(0, 11, MOD_NOREPEAT, VK_MEDIA_PLAY_PAUSE);
        let _ = RegisterHotKey(0, 12, MOD_NOREPEAT, VK_MEDIA_NEXT);
        let _ = RegisterHotKey(0, 13, MOD_NOREPEAT, VK_MEDIA_PREV);

        let mut msg = std::mem::zeroed::<Msg>();
        while GetMessageW(&mut msg, 0, 0, 0) > 0 {
            if msg.message == WM_HOTKEY {
                let action = match msg.wparam {
                    1 | 11 => Some("toggle"),
                    2 | 12 => Some("next"),
                    3 | 13 => Some("prev"),
                    _ => None,
                };
                if let Some(act) = action {
                    let _ = app.emit("desktop-media-action", act);
                }
            }
        }
    });
}

#[cfg(not(windows))]
pub fn spawn_global_media_hotkeys<R: Runtime>(_app: AppHandle<R>) {}

/// Giữ tiến trình âm thanh Windows không bị Modern Standby đóng băng khi tắt màn hình / khóa máy (Win+L),
/// nhưng KHÔNG đặt ES_DISPLAY_REQUIRED để màn hình vẫn tự tắt tiết kiệm điện bình thường.
/// Mọi lệnh SetThreadExecutionState chạy trên DUY NHẤT 1 luồng chuyên biệt để không bao giờ rò rỉ cờ ES_SYSTEM_REQUIRED sang luồng Tokio khác.
#[cfg(windows)]
pub fn set_playback_awake(is_playing: bool) {
    use std::sync::{mpsc, OnceLock};

    #[link(name = "kernel32")]
    extern "system" {
        fn SetThreadExecutionState(es_flags: u32) -> u32;
    }
    const ES_CONTINUOUS: u32 = 0x8000_0000;
    const ES_SYSTEM_REQUIRED: u32 = 0x0000_0001;

    static AWAKE_TX: OnceLock<mpsc::Sender<bool>> = OnceLock::new();
    let tx = AWAKE_TX.get_or_init(|| {
        let (sender, receiver) = mpsc::channel::<bool>();
        let _ = std::thread::Builder::new()
            .name("tecymisut-keep-awake".to_string())
            .spawn(move || {
                while let Ok(playing) = receiver.recv() {
                    let flags = if playing {
                        ES_CONTINUOUS | ES_SYSTEM_REQUIRED
                    } else {
                        ES_CONTINUOUS
                    };
                    unsafe {
                        let _ = SetThreadExecutionState(flags);
                    }
                }
                // Dọn sạch cờ giữ thức khi kênh đóng
                unsafe {
                    let _ = SetThreadExecutionState(ES_CONTINUOUS);
                }
            });
        sender
    });
    let _ = tx.send(is_playing);
}

#[cfg(not(windows))]
pub fn set_playback_awake(_is_playing: bool) {}
