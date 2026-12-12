// Bespoke 2-tone monochrome vector SVG icon pack for Tecymisut (Windows & Web)
// Mirrors Android TecyIcons.kt so every badge, shop price, quest & title is crisp with zero system emojis.

const GLYPH_SVG = {
  gem: `
    <polygon points="6.5,3.5 17.5,3.5 22,9.5 12,21 2,9.5" fill="#7e7e8a" stroke="#f4f4f5" stroke-width="0.9" stroke-linejoin="round"/>
    <polygon points="6.5,3.5 17.5,3.5 15.5,9.5 8.5,9.5" fill="#f4f4f5"/>
    <polygon points="2,9.5 6.5,3.5 8.5,9.5" fill="#f4f4f5" fill-opacity="0.72"/>
    <polygon points="17.5,3.5 22,9.5 15.5,9.5" fill="#7e7e8a"/>
    <polygon points="8.5,9.5 15.5,9.5 12,21" fill="#f4f4f5" fill-opacity="0.88"/>
    <polygon points="15.5,9.5 22,9.5 12,21" fill="#7e7e8a"/>
    <path d="M2.4 9.5H21.6M6.5 3.5L8.5 9.5L12 20.5M17.5 3.5L15.5 9.5L12 20.5" stroke="#121215" stroke-opacity="0.35" stroke-width="0.8" fill="none"/>`,

  headphones: `
    <path d="M4 12a8 8 0 0 1 16 0" stroke="#7e7e8a" stroke-width="2.4" stroke-linecap="round" fill="none"/>
    <rect x="2.5" y="11.5" width="4.6" height="8.2" rx="2.3" fill="#f4f4f5"/>
    <rect x="16.9" y="11.5" width="4.6" height="8.2" rx="2.3" fill="#f4f4f5"/>
    <path d="M5.9 13.2v4.8M18.1 13.2v4.8" stroke="#121215" stroke-opacity="0.35" stroke-width="1" stroke-linecap="round"/>`,

  target: `
    <circle cx="12" cy="12" r="9.4" fill="#7e7e8a"/>
    <circle cx="12" cy="12" r="6.6" fill="#f4f4f5"/>
    <circle cx="12" cy="12" r="3.9" fill="#7e7e8a"/>
    <circle cx="12" cy="12" r="1.8" fill="#f4f4f5"/>
    <path d="M12.2 11.8L20.5 3.5" stroke="#f4f4f5" stroke-width="1.6" stroke-linecap="round"/>
    <path d="M17.5 3.2L20.5 3.5L20.8 6.5" stroke="#f4f4f5" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" fill="none"/>`,

  trophy: `
    <path d="M5.6 5.8C3.2 5.8 2.8 11.4 6.2 11.8M18.4 5.8C20.8 5.8 21.2 11.4 17.8 11.8" stroke="#7e7e8a" stroke-width="1.8" stroke-linecap="round" fill="none"/>
    <path d="M6.2 3.8H17.8L16.6 11.2C16.2 14.5 14.2 15.8 12 15.8C9.8 15.8 7.8 14.5 7.4 11.2Z" fill="#f4f4f5"/>
    <path d="M9 5.8L9.5 11.8" stroke="#121215" stroke-opacity="0.22" stroke-width="1.3" stroke-linecap="round"/>
    <rect x="10.6" y="15.4" width="2.8" height="3.6" fill="#7e7e8a"/>
    <rect x="7.2" y="18.6" width="9.6" height="2.4" rx="1.2" fill="#f4f4f5"/>`,

  medal: `
    <polygon points="6.5,2.5 10.5,2.5 12.2,9.5 8.8,9.5" fill="#7e7e8a"/>
    <polygon points="13.5,2.5 17.5,2.5 15.2,9.5 11.8,9.5" fill="#7e7e8a" fill-opacity="0.72"/>
    <circle cx="12" cy="14.8" r="6.8" fill="#f4f4f5"/>
    <circle cx="12" cy="14.8" r="5.2" stroke="#7e7e8a" stroke-opacity="0.55" stroke-width="1" fill="none"/>
    <polygon points="12,11.6 12.9,13.6 15,13.8 13.4,15.2 13.9,17.3 12,16.2 10.1,17.3 10.6,15.2 9,13.8 11.1,13.6" fill="#121215"/>`,

  crown: `
    <polygon points="3,18.5 3.5,8.2 8.2,12.2 12,5.2 15.8,12.2 20.5,8.2 21,18.5" fill="#f4f4f5"/>
    <rect x="3" y="17.5" width="18" height="2.5" rx="1.2" fill="#7e7e8a"/>
    <circle cx="12" cy="4.4" r="1.3" fill="#f4f4f5"/>
    <circle cx="3.5" cy="7.4" r="1.1" fill="#7e7e8a"/>
    <circle cx="20.5" cy="7.4" r="1.1" fill="#7e7e8a"/>
    <circle cx="12" cy="15.2" r="1.2" fill="#121215"/>`,

  supreme_crest: `
    <path d="M12 2.2C15.2 6.2 15 11.2 12 15.5C9 11.2 8.8 6.2 12 2.2Z" fill="#f4f4f5"/>
    <path d="M11 14.5C5.2 14.2 3.2 9.2 6.2 7.2C8.2 6 9.4 9.8 8.5 12.2Z" fill="#f4f4f5"/>
    <path d="M13 14.5C18.8 14.2 20.8 9.2 17.8 7.2C15.8 6 14.6 9.8 15.5 12.2Z" fill="#f4f4f5"/>
    <rect x="6.5" y="14.6" width="11" height="2" rx="1" fill="#f4f4f5"/>
    <polygon points="12,21.8 9.2,16.6 14.8,16.6" fill="#f4f4f5"/>`,

  shop: `
    <path d="M8.2 7.8V6.4a3.8 3.8 0 0 1 7.6 0v1.4" stroke="#7e7e8a" stroke-width="2" stroke-linecap="round" fill="none"/>
    <path d="M5.2 7.8H18.8L20.2 20.2a1.4 1.4 0 0 1-1.4 1.4H5.2a1.4 1.4 0 0 1-1.4-1.4Z" fill="#f4f4f5"/>
    <path d="M12 10.9L13.1 13.4L15.6 14.5L13.1 15.6L12 18.1L10.9 15.6L8.4 14.5L10.9 13.4Z" fill="#121215"/>`,

  frame: `
    <rect x="3" y="3" width="18" height="18" rx="3.5" stroke="#f4f4f5" stroke-width="2.4" fill="#7e7e8a"/>
    <circle cx="14.8" cy="9.2" r="1.6" fill="#f4f4f5"/>
    <polygon points="6.2,17.5 10.5,11.5 13.8,15 15.6,13 17.8,17.5" fill="#f4f4f5"/>`,

  card_vfx: `
    <path d="M12 2.2V7.8M12 16.2V21.8M2.2 12H7.8M16.2 12H21.8" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <path d="M5.4 5.4L8.8 8.8M15.2 15.2L18.6 18.6M18.6 5.4L15.2 8.8M8.8 15.2L5.4 18.6" stroke="#f4f4f5" stroke-width="1.6" stroke-linecap="round"/>
    <path d="M12 7.6L13.3 10.7L16.4 12L13.3 13.3L12 16.4L10.7 13.3L7.6 12L10.7 10.7Z" fill="#f4f4f5"/>`,

  sparkles: `
    <path d="M10.2 4.4L12.2 10.2L18 12.2L12.2 14.2L10.2 20L8.2 14.2L2.4 12.2L8.2 10.2Z" fill="#f4f4f5"/>
    <path d="M10.2 8.2L11.2 11.2L14.2 12.2L11.2 13.2L10.2 16.2L9.2 13.2L6.2 12.2L9.2 11.2Z" fill="#121215" fill-opacity="0.22"/>
    <path d="M18.2 2.4L19.1 5.3L22 6.2L19.1 7.1L18.2 10L17.3 7.1L14.4 6.2L17.3 5.3Z" fill="#7e7e8a"/>
    <path d="M18 15.4L18.7 17.5L20.8 18.2L18.7 18.9L18 21L17.3 18.9L15.2 18.2L17.3 17.5Z" fill="#7e7e8a"/>`,

  flame: `
    <path d="M12.2 2.2C16.8 6.5 19.6 10.2 19.2 14.8C18.9 18.8 15.8 21.5 12 21.5C8 21.5 4.8 18.6 4.8 14.5C4.8 11.4 6.8 8.8 8.2 7C8 9.4 9.4 10.6 10.2 10C10 7.2 10.8 4.5 12.2 2.2Z" fill="#f4f4f5"/>
    <path d="M12 11.2C14.5 13.6 15.4 16 14.8 18.2C14.3 19.8 13.2 20.6 12 20.6C10.6 20.6 9.4 19.4 9.2 17.6C9 15.4 10.4 13.2 12 11.2Z" fill="#7e7e8a"/>`,

  lightning: `
    <polygon points="13.8,2.2 5.5,13 11.4,13 9.8,21.8 18.8,10.6 12.8,10.6" fill="#f4f4f5" stroke="#f4f4f5" stroke-width="0.9" stroke-linejoin="round"/>`,

  heart: `
    <path d="M12 20.6C5.6 15.8 2.8 12 2.8 8.4C2.8 5.2 5.4 3.2 8.2 3.2C10 3.2 11.4 4.2 12 5.6C12.6 4.2 14 3.2 15.8 3.2C18.6 3.2 21.2 5.2 21.2 8.4C21.2 12 18.4 15.8 12 20.6Z" fill="#f4f4f5"/>
    <path d="M6.2 8.2C6.4 6.4 7.8 5.4 9.4 5.6" stroke="#121215" stroke-opacity="0.25" stroke-width="1.3" stroke-linecap="round" fill="none"/>`,

  heart_outline: `
    <path d="M12 20.6C5.6 15.8 2.8 12 2.8 8.4C2.8 5.2 5.4 3.2 8.2 3.2C10 3.2 11.4 4.2 12 5.6C12.6 4.2 14 3.2 15.8 3.2C18.6 3.2 21.2 5.2 21.2 8.4C21.2 12 18.4 15.8 12 20.6Z" stroke="#f4f4f5" stroke-width="2" stroke-linejoin="round" fill="none"/>`,

  heart_broken: `
    <path d="M12 20.6C5.6 15.8 2.8 12 2.8 8.4C2.8 5.2 5.4 3.2 8.2 3.2C10 3.2 11.4 4.2 12 5.6C12.6 4.2 14 3.2 15.8 3.2C18.6 3.2 21.2 5.2 21.2 8.4C21.2 12 18.4 15.8 12 20.6Z" fill="#f4f4f5"/>
    <path d="M12.2 7.2L10.5 11.4L13.4 13.6L11.4 19.2" stroke="#121215" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" fill="none"/>`,

  users: `
    <circle cx="16.6" cy="8.2" r="3" fill="#7e7e8a"/>
    <path d="M13.2 19.2C13.5 15.2 15.2 13.6 17.4 13.6C19.6 13.6 21.4 15.2 21.6 19.2Z" fill="#7e7e8a"/>
    <circle cx="9.4" cy="7.8" r="3.6" fill="#f4f4f5"/>
    <path d="M2.8 20.2C3.2 15 5.8 13.2 9.4 13.2C13 13.2 15.6 15 16 20.2Z" fill="#f4f4f5"/>`,

  chat: `
    <path d="M4.2 5H19.8A2.2 2.2 0 0 1 22 7.2V15.4A2.2 2.2 0 0 1 19.8 17.6H9.4L4.8 21.2L5.6 17.6H4.2A2.2 2.2 0 0 1 2 15.4V7.2A2.2 2.2 0 0 1 4.2 5Z" fill="#f4f4f5"/>
    <circle cx="8.2" cy="11.4" r="1.25" fill="#121215"/>
    <circle cx="12" cy="11.4" r="1.25" fill="#121215"/>
    <circle cx="15.8" cy="11.4" r="1.25" fill="#121215"/>`,

  send: `
    <polygon points="21.4,3.2 2.6,10.6 9.8,13.6 12.8,20.8" fill="#f4f4f5"/>
    <line x1="9.8" y1="13.6" x2="20.6" y2="3.8" stroke="#f4f4f5" stroke-opacity="0.7" stroke-width="1.2" stroke-linecap="round"/>`,

  gift: `
    <rect x="4" y="10.6" width="16" height="10.4" rx="2" fill="#7e7e8a"/>
    <rect x="2.8" y="7.4" width="18.4" height="3.6" rx="1.2" fill="#f4f4f5"/>
    <rect x="10.6" y="7.4" width="2.8" height="13.6" fill="#f4f4f5"/>
    <ellipse cx="9.1" cy="5.3" rx="2.5" ry="2.1" stroke="#f4f4f5" stroke-width="1.8" fill="none"/>
    <ellipse cx="14.9" cy="5.3" rx="2.5" ry="2.1" stroke="#f4f4f5" stroke-width="1.8" fill="none"/>`,

  lock: `
    <path d="M7.2 10.2V7.8a4.8 4.8 0 0 1 9.6 0v2.4" stroke="#f4f4f5" stroke-width="2.4" stroke-linecap="round" fill="none"/>
    <rect x="4.8" y="10.2" width="14.4" height="10.8" rx="2.6" fill="#f4f4f5"/>
    <circle cx="12" cy="14.8" r="1.6" fill="#7e7e8a"/>
    <line x1="12" y1="15.6" x2="12" y2="18.2" stroke="#7e7e8a" stroke-width="1.6" stroke-linecap="round"/>`,

  music_note: `
    <path d="M9.2 16.5V5.4L19.6 3.4V14.5M9.2 8.8L19.6 6.8" stroke="#7e7e8a" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    <ellipse cx="7.2" cy="16.8" rx="2.8" ry="2.2" fill="#f4f4f5"/>
    <ellipse cx="17.6" cy="14.8" rx="2.8" ry="2.2" fill="#f4f4f5"/>`,

  vinyl: `
    <circle cx="12" cy="12" r="9.6" fill="#7e7e8a"/>
    <circle cx="12" cy="12" r="7.6" stroke="#f4f4f5" stroke-opacity="0.4" stroke-width="1" fill="none"/>
    <circle cx="12" cy="12" r="5.6" stroke="#f4f4f5" stroke-opacity="0.4" stroke-width="1" fill="none"/>
    <circle cx="12" cy="12" r="3.4" fill="#f4f4f5"/>
    <circle cx="12" cy="12" r="1.2" fill="#121215"/>`,

  mic: `
    <rect x="8.4" y="2.8" width="7.2" height="10.6" rx="3.6" fill="#f4f4f5"/>
    <line x1="9.5" y1="6.2" x2="14.5" y2="6.2" stroke="#121215" stroke-opacity="0.4" stroke-width="1" stroke-linecap="round"/>
    <line x1="9.5" y1="8.6" x2="14.5" y2="8.6" stroke="#121215" stroke-opacity="0.4" stroke-width="1" stroke-linecap="round"/>
    <path d="M5.6 11.8a6.4 6.4 0 0 0 12.8 0M12 18.2v2.4M8.2 20.6h7.6" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round" fill="none"/>`,

  piano: `
    <rect x="3" y="5" width="18" height="14" rx="2.4" fill="#f4f4f5" stroke="#f4f4f5" stroke-width="1.5"/>
    <path d="M7.5 5.5V18.5M12 5.5V18.5M16.5 5.5V18.5" stroke="#f4f4f5" stroke-width="0.9"/>
    <rect x="6.1" y="5.2" width="2.7" height="8.2" rx="0.6" fill="#121215"/>
    <rect x="10.6" y="5.2" width="2.7" height="8.2" rx="0.6" fill="#121215"/>
    <rect x="15.1" y="5.2" width="2.7" height="8.2" rx="0.6" fill="#121215"/>`,

  guitar: `
    <g transform="rotate(-42 12 12)">
      <line x1="12" y1="3" x2="12" y2="13" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
      <rect x="10.4" y="2" width="3.2" height="2.6" rx="0.8" fill="#7e7e8a"/>
      <circle cx="12" cy="13.6" r="3.6" fill="#7e7e8a"/>
      <circle cx="12" cy="17.5" r="4.6" fill="#7e7e8a"/>
      <circle cx="12" cy="14.5" r="1.6" fill="#121215"/>
    </g>`,

  cloud: `
    <circle cx="9.5" cy="12.2" r="4.6" fill="#f4f4f5"/>
    <circle cx="14" cy="11.2" r="5.6" fill="#f4f4f5"/>
    <circle cx="6.4" cy="14.2" r="3.8" fill="#7e7e8a"/>
    <rect x="4.2" y="13.4" width="15.6" height="5.2" rx="2.6" fill="#f4f4f5"/>`,

  equalizer: `
    <line x1="6.2" y1="4.2" x2="6.2" y2="19.8" stroke="#7e7e8a" stroke-opacity="0.4" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="6.2" y1="9" x2="6.2" y2="19.8" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <circle cx="6.2" cy="9" r="2.2" fill="#f4f4f5"/><circle cx="6.2" cy="9" r="1.1" fill="#121215"/>
    <line x1="12" y1="4.2" x2="12" y2="19.8" stroke="#7e7e8a" stroke-opacity="0.4" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="12" y1="14.8" x2="12" y2="19.8" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <circle cx="12" cy="14.8" r="2.2" fill="#f4f4f5"/><circle cx="12" cy="14.8" r="1.1" fill="#121215"/>
    <line x1="17.8" y1="4.2" x2="17.8" y2="19.8" stroke="#7e7e8a" stroke-opacity="0.4" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="17.8" y1="7.4" x2="17.8" y2="19.8" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <circle cx="17.8" cy="7.4" r="2.2" fill="#f4f4f5"/><circle cx="17.8" cy="7.4" r="1.1" fill="#121215"/>`,

  eye: `
    <path d="M2.4 12C5.8 6.2 18.2 6.2 21.6 12C18.2 17.8 5.8 17.8 2.4 12Z" fill="#f4f4f5" fill-opacity="0.18" stroke="#f4f4f5" stroke-width="1.9" stroke-linejoin="round"/>
    <circle cx="12" cy="12" r="3.4" fill="#f4f4f5"/>
    <circle cx="12" cy="12" r="1.6" fill="#121215"/>
    <circle cx="13.1" cy="10.9" r="0.9" fill="#f4f4f5"/>`,

  refresh: `
    <path d="M19.5 9.2A7.8 7.8 0 1 0 18.4 16.6" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round" fill="none"/>
    <polyline points="19.6,4.2 19.6,9.6 14.2,9.6" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>`,

  font: `
    <polyline points="4,18.8 9.2,5.2 14.4,18.8" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    <line x1="6" y1="14.2" x2="12.4" y2="14.2" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <circle cx="17.6" cy="15.6" r="2.8" stroke="#f4f4f5" stroke-width="2" fill="none"/>
    <line x1="20.4" y1="12.6" x2="20.4" y2="18.6" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>`,

  palette: `
    <circle cx="12" cy="12" r="8.8" fill="#f4f4f5"/>
    <circle cx="16.2" cy="15.2" r="2" fill="#121215"/>
    <circle cx="8.2" cy="9.2" r="1.7" fill="#7e7e8a"/>
    <circle cx="12.2" cy="7.2" r="1.7" fill="#7e7e8a"/>
    <circle cx="16.2" cy="9.6" r="1.7" fill="#f4f4f5"/>
    <circle cx="8" cy="14.2" r="1.7" fill="#7e7e8a"/>`,

  camera: `
    <rect x="8.2" y="4.4" width="7.6" height="3.6" rx="1.4" fill="#7e7e8a"/>
    <rect x="2.8" y="6.8" width="18.4" height="13" rx="3" fill="#f4f4f5"/>
    <circle cx="12" cy="13.3" r="4" fill="#121215"/>
    <circle cx="12" cy="13.3" r="2.5" fill="#f4f4f5"/>
    <circle cx="13" cy="12.3" r="0.9" fill="#f4f4f5"/>
    <circle cx="18" cy="9.4" r="1" fill="#7e7e8a"/>`,

  copy: `
    <rect x="8.2" y="3.6" width="11.6" height="14.2" rx="2.2" stroke="#f4f4f5" stroke-width="1.9" fill="none"/>
    <rect x="4.2" y="6.6" width="11.6" height="14.2" rx="2.2" fill="#f4f4f5"/>
    <line x1="7" y1="11.2" x2="13" y2="11.2" stroke="#f4f4f5" stroke-width="1.4" stroke-linecap="round"/>
    <line x1="7" y1="14.8" x2="11.6" y2="14.8" stroke="#f4f4f5" stroke-width="1.4" stroke-linecap="round"/>`,

  chart: `
    <rect x="3.6" y="12.6" width="4.2" height="8" rx="1.2" fill="#7e7e8a"/>
    <rect x="9.9" y="7.2" width="4.2" height="13.4" rx="1.2" fill="#f4f4f5" fill-opacity="0.72"/>
    <rect x="16.2" y="3.6" width="4.2" height="17" rx="1.2" fill="#f4f4f5"/>`,

  door_out: `
    <polyline points="11.5,4 5.4,4 5.4,20 11.5,20" stroke="#7e7e8a" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
    <line x1="10" y1="12" x2="20.2" y2="12" stroke="#7e7e8a" stroke-width="2.2" stroke-linecap="round"/>
    <polyline points="16.4,8.2 20.4,12 16.4,15.8" stroke="#7e7e8a" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>`,

  sun: `
    <circle cx="12" cy="12" r="5" fill="#f4f4f5"/>
    <path d="M12 2.2V5.2M12 18.8V21.8M2.2 12H5.2M18.8 12H21.8M5.1 5.1L7.2 7.2M16.8 16.8L18.9 18.9M18.9 5.1L16.8 7.2M7.2 16.8L5.1 18.9" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>`,

  moon: `
    <path d="M14.8 3.4C8.2 3.8 3.6 9.6 5.2 15.8C6.6 21 13.4 22.4 18.6 18.6C13.2 19.2 9.8 14.8 10.6 9.8C11.1 6.8 12.8 4.6 14.8 3.4Z" fill="#f4f4f5"/>
    <path d="M17.8 4.6L18.5 6.7L20.6 7.4L18.5 8.1L17.8 10.2L17.1 8.1L15 7.4L17.1 6.7Z" fill="#f4f4f5"/>`,

  calendar: `
    <rect x="3.4" y="5.2" width="17.2" height="15.6" rx="2.6" fill="#f4f4f5"/>
    <rect x="3.4" y="5.2" width="17.2" height="5" rx="2.2" fill="#7e7e8a"/>
    <line x1="8" y1="3" x2="8" y2="6.6" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <line x1="16" y1="3" x2="16" y2="6.6" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <circle cx="7.6" cy="13.6" r="1.2" fill="#7e7e8a"/><circle cx="12" cy="13.6" r="1.2" fill="#121215"/><circle cx="16.4" cy="13.6" r="1.2" fill="#7e7e8a"/>
    <circle cx="7.6" cy="17.4" r="1.2" fill="#7e7e8a"/><circle cx="12" cy="17.4" r="1.2" fill="#7e7e8a"/><circle cx="16.4" cy="17.4" r="1.2" fill="#7e7e8a"/>`,

  clock: `
    <line x1="9.5" y1="2.6" x2="14.5" y2="2.6" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <circle cx="12" cy="13" r="8.2" fill="#7e7e8a" stroke="#f4f4f5" stroke-width="2"/>
    <line x1="12" y1="13" x2="12" y2="8.2" stroke="#f4f4f5" stroke-width="1.8" stroke-linecap="round"/>
    <line x1="12" y1="13" x2="15.6" y2="14.8" stroke="#f4f4f5" stroke-width="1.8" stroke-linecap="round"/>
    <circle cx="12" cy="13" r="1.2" fill="#f4f4f5"/>`,

  hourglass: `
    <line x1="6" y1="3.2" x2="18" y2="3.2" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="6" y1="20.8" x2="18" y2="20.8" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <polygon points="7.2,4 16.8,4 12.8,12 16.8,20 7.2,20 11.2,12" fill="#f4f4f5" fill-opacity="0.24" stroke="#f4f4f5" stroke-width="1.6" stroke-linejoin="round"/>
    <polygon points="8.8,19.2 12,14.8 15.2,19.2" fill="#f4f4f5"/>`,

  galaxy: `
    <circle cx="12" cy="12" r="5.2" fill="#f4f4f5"/>
    <ellipse cx="12" cy="12" rx="10" ry="3.4" transform="rotate(-24 12 12)" stroke="#f4f4f5" stroke-width="1.9" fill="none"/>
    <circle cx="19" cy="5.2" r="1.2" fill="#f4f4f5"/>`,

  sword: `
    <line x1="4.5" y1="4.5" x2="17" y2="17" stroke="#f4f4f5" stroke-width="2.3" stroke-linecap="round"/>
    <line x1="14.5" y1="19.2" x2="19.2" y2="14.5" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="17" y1="17" x2="20" y2="20" stroke="#f4f4f5" stroke-width="2.4" stroke-linecap="round"/>
    <line x1="19.5" y1="4.5" x2="7" y2="17" stroke="#f4f4f5" stroke-width="2.3" stroke-linecap="round"/>
    <line x1="4.8" y1="14.5" x2="9.5" y2="19.2" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="7" y1="17" x2="4" y2="20" stroke="#f4f4f5" stroke-width="2.4" stroke-linecap="round"/>`,

  shield: `
    <path d="M12 2.6L20 5.8L19.4 13C19 17.2 15.6 20 12 21.6C8.4 20 5 17.2 4.6 13L4 5.8Z" fill="#f4f4f5" stroke="#f4f4f5" stroke-width="1.3" stroke-linejoin="round"/>
    <path d="M12 3.6L19 6.4L18.5 12.8C18.2 16.4 15 19 12 20.4Z" fill="#f4f4f5" fill-opacity="0.22"/>`,

  wing: `
    <path d="M4 19.5C5 10.2 11.4 4.2 20.6 4.2C19.4 8.8 16.6 11.6 13.4 13C15.6 13.2 16.6 15 12.2 16.8C9.4 18 6.6 18.6 4 19.5Z" fill="#f4f4f5"/>`,

  wand: `
    <line x1="4.2" y1="19.8" x2="15.4" y2="8.6" stroke="#f4f4f5" stroke-width="2.5" stroke-linecap="round"/>
    <polygon points="17.4,2.4 18.6,5.1 21.6,5.4 19.3,7.3 20,10.2 17.4,8.7 14.8,10.2 15.5,7.3 13.2,5.4 16.2,5.1" fill="#f4f4f5"/>`,

  compass: `
    <circle cx="12" cy="12" r="9.2" fill="#7e7e8a" stroke="#f4f4f5" stroke-width="2"/>
    <polygon points="16.2,7.8 13.2,13.2 10.8,10.8" fill="#7e7e8a"/>
    <polygon points="7.8,16.2 10.8,10.8 13.2,13.2" fill="#f4f4f5"/>
    <circle cx="12" cy="12" r="1.3" fill="#f4f4f5"/>`,

  snowflake: `
    <path d="M12 3V21M4.2 7.5L19.8 16.5M19.8 7.5L4.2 16.5" stroke="#f4f4f5" stroke-width="1.8" stroke-linecap="round"/>
    <circle cx="12" cy="12" r="2" fill="#f4f4f5"/>`,

  sakura: `
    <g fill="#f4f4f5">
      <ellipse cx="12" cy="6.6" rx="2.8" ry="3.8"/>
      <ellipse cx="12" cy="6.6" rx="2.8" ry="3.8" transform="rotate(72 12 12)"/>
      <ellipse cx="12" cy="6.6" rx="2.8" ry="3.8" transform="rotate(144 12 12)"/>
      <ellipse cx="12" cy="6.6" rx="2.8" ry="3.8" transform="rotate(216 12 12)"/>
      <ellipse cx="12" cy="6.6" rx="2.8" ry="3.8" transform="rotate(288 12 12)"/>
    </g>
    <circle cx="12" cy="12" r="2.2" fill="#f4f4f5"/>`,

  butterfly: `
    <ellipse cx="7.2" cy="8.4" rx="4.2" ry="3.8" fill="#f4f4f5"/>
    <ellipse cx="16.8" cy="8.4" rx="4.2" ry="3.8" fill="#f4f4f5"/>
    <ellipse cx="8" cy="15.4" rx="3.2" ry="3.4" fill="#f4f4f5"/>
    <ellipse cx="16" cy="15.4" rx="3.2" ry="3.4" fill="#f4f4f5"/>
    <rect x="11.1" y="6.6" width="1.8" height="11.6" rx="0.9" fill="#7e7e8a"/>`,

  wave: `
    <path d="M2.4 16.5C5 8 12.5 4.4 17.2 7.8C19.6 9.6 18.8 13 15.8 12.8C13.6 12.6 13.4 10.6 14.8 10C11.6 9.4 9.2 12.6 11.4 15.8C14 19.2 19.2 17.8 21.6 16.2V19.6H2.4Z" fill="#7e7e8a"/>`,

  leaf: `
    <path d="M4.2 19.8C4.6 9.6 10.4 4.4 19.8 4.2C19.6 13.6 14.4 19.4 4.2 19.8Z" fill="#f4f4f5"/>
    <line x1="4.8" y1="19.2" x2="16" y2="8" stroke="#f4f4f5" stroke-opacity="0.65" stroke-width="1.4" stroke-linecap="round"/>`,

  gear: `
    <path d="M12 2.2V21.8M2.2 12H21.8M5.1 5.1L18.9 18.9M18.9 5.1L5.1 18.9" stroke="#f4f4f5" stroke-width="3" stroke-linecap="round"/>
    <circle cx="12" cy="12" r="6.8" fill="#f4f4f5"/>
    <circle cx="12" cy="12" r="3" fill="#121215"/>`,

  gamepad: `
    <rect x="2.4" y="6.8" width="19.2" height="11" rx="5.2" fill="#7e7e8a"/>
    <path d="M6.2 12.2H10M8.1 10.3V14.1" stroke="#f4f4f5" stroke-width="1.6" stroke-linecap="round"/>
    <circle cx="15.2" cy="13.4" r="1.2" fill="#f4f4f5"/>
    <circle cx="17.6" cy="11.2" r="1.2" fill="#7e7e8a"/>`,

  orb: `
    <circle cx="12" cy="10.5" r="7.4" fill="#7e7e8a"/>
    <path d="M7.6 8.2A5.2 5.2 0 0 1 11.4 5.5" stroke="#f4f4f5" stroke-opacity="0.7" stroke-width="1.3" stroke-linecap="round" fill="none"/>
    <rect x="6.8" y="18" width="10.4" height="2.8" rx="1.4" fill="#f4f4f5"/>`,

  signal: `
    <circle cx="12" cy="12" r="2.2" fill="#f4f4f5"/>
    <path d="M15.8 8.2a5.4 5.4 0 0 1 0 7.6M8.2 15.8a5.4 5.4 0 0 1 0-7.6M18.2 5.8a8.8 8.8 0 0 1 0 12.4M5.8 18.2a8.8 8.8 0 0 1 0-12.4M12 14.2V20.6" stroke="#f4f4f5" stroke-width="1.8" stroke-linecap="round" fill="none"/>`,

  mystery: `
    <circle cx="12" cy="12" r="9.4" fill="#7e7e8a"/>
    <path d="M9.2 9.4a2.9 2.9 0 0 1 5.6 0.8c0 1.8-2.8 2.2-2.8 4.2" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round" fill="none"/>
    <circle cx="12" cy="17.6" r="1.3" fill="#f4f4f5"/>`,

  star: `
    <polygon points="12,2.6 14.8,8.5 21.3,9.3 16.5,13.8 17.7,20.2 12,17.1 6.3,20.2 7.5,13.8 2.7,9.3 9.2,8.5" fill="#f4f4f5"/>`,

  check: `
    <polyline points="4.6,12.4 9.8,17.6 19.6,6.8" stroke="#f4f4f5" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" fill="none"/>`,

  close: `
    <line x1="6" y1="6" x2="18" y2="18" stroke="#f4f4f5" stroke-width="2.4" stroke-linecap="round"/>
    <line x1="18" y1="6" x2="6" y2="18" stroke="#f4f4f5" stroke-width="2.4" stroke-linecap="round"/>`,

  coffee: `
    <rect x="4.4" y="9.6" width="12" height="10.2" rx="2.4" fill="#7e7e8a"/>
    <path d="M16.4 11.4a3 3 0 0 1 0 5.8" stroke="#7e7e8a" stroke-width="2" fill="none"/>
    <line x1="8.2" y1="4.4" x2="8.2" y2="7.6" stroke="#f4f4f5" stroke-width="1.6" stroke-linecap="round"/>
    <line x1="12.2" y1="3.6" x2="12.2" y2="7.6" stroke="#f4f4f5" stroke-width="1.6" stroke-linecap="round"/>`,

  rocket: `
    <g transform="rotate(45 12 12)">
      <path d="M12 2.4C15.6 5.8 16 11.4 15.2 16.2H8.8C8 11.4 8.4 5.8 12 2.4Z" fill="#f4f4f5"/>
      <circle cx="12" cy="9.6" r="2" fill="#121215"/><circle cx="12" cy="9.6" r="1.1" fill="#f4f4f5"/>
      <polygon points="9.8,16.4 12,21.8 14.2,16.4" fill="#f4f4f5"/>
    </g>`,

  cat: `
    <path d="M4.6 5L9.4 8.2H14.6L19.4 5L19.8 14.2C19.8 18.4 16.4 20.6 12 20.6C7.6 20.6 4.2 18.4 4.2 14.2Z" fill="#f4f4f5"/>
    <circle cx="9" cy="13.8" r="1.4" fill="#f4f4f5"/>
    <circle cx="15" cy="13.8" r="1.4" fill="#f4f4f5"/>
    <circle cx="12" cy="16.2" r="0.9" fill="#f4f4f5"/>`,

  ghost: `
    <path d="M5 11.4C5 5.6 8.2 3.4 12 3.4C15.8 3.4 19 5.6 19 11.4V20.2L16 18L12 20.4L8 18L5 20.2Z" fill="#f4f4f5"/>
    <circle cx="9.6" cy="11" r="1.5" fill="#121215"/>
    <circle cx="14.4" cy="11" r="1.5" fill="#121215"/>`,

  dragon: `
    <polygon points="4,5.2 9.2,8.8 12,3.6 14.8,8.8 20,5.2 18,15.8 12,21 6,15.8" fill="#f4f4f5"/>
    <circle cx="9.4" cy="13.2" r="1.4" fill="#f4f4f5"/>
    <circle cx="14.6" cy="13.2" r="1.4" fill="#f4f4f5"/>`,

  infinity: `
    <circle cx="7.6" cy="12" r="4.4" stroke="#f4f4f5" stroke-width="2.4" fill="none"/>
    <circle cx="16.4" cy="12" r="4.4" stroke="#f4f4f5" stroke-width="2.4" fill="none"/>`,

  volcano: `
    <polygon points="3.2,20.2 9.2,8.4 14.8,8.4 20.8,20.2" fill="#7e7e8a"/>
    <polygon points="9.4,8.4 14.6,8.4 13.2,13.4 11.6,11.4 10,14.2" fill="#7e7e8a"/>
    <circle cx="12" cy="5.2" r="1.6" fill="#f4f4f5"/>
    <circle cx="8.8" cy="4.4" r="1.1" fill="#7e7e8a"/>
    <circle cx="15.2" cy="4.6" r="1.1" fill="#7e7e8a"/>`,

  berry: `
    <path d="M12 20.8C6.2 17.6 5.2 11.4 7.6 8.2C9.4 6.6 14.6 6.6 16.4 8.2C18.8 11.4 17.8 17.6 12 20.8Z" fill="#7e7e8a"/>
    <line x1="7.6" y1="6.8" x2="16.4" y2="6.8" stroke="#f4f4f5" stroke-width="2.2" stroke-linecap="round"/>
    <line x1="12" y1="4" x2="12" y2="7.6" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <circle cx="9.6" cy="12" r="0.8" fill="#f4f4f5"/><circle cx="14.2" cy="12.6" r="0.8" fill="#f4f4f5"/><circle cx="11.8" cy="16" r="0.8" fill="#f4f4f5"/>`,

  robot: `
    <line x1="12" y1="3" x2="12" y2="6.4" stroke="#f4f4f5" stroke-width="2" stroke-linecap="round"/>
    <circle cx="12" cy="3" r="1.5" fill="#7e7e8a"/>
    <rect x="4.2" y="6.4" width="15.6" height="13.4" rx="3.4" fill="#f4f4f5"/>
    <rect x="6.4" y="9.6" width="11.2" height="5.2" rx="1.8" fill="#121215"/>
    <circle cx="9.6" cy="12.2" r="1.4" fill="#f4f4f5"/>
    <circle cx="14.4" cy="12.2" r="1.4" fill="#f4f4f5"/>`,

  lang_vi: `
    <rect x="2" y="5" width="20" height="14" rx="2.6" fill="#7e7e8a"/>
    <polygon points="12,8.1 13.05,11.1 16.2,11.1 13.65,12.95 14.6,15.9 12,14.1 9.4,15.9 10.35,12.95 7.8,11.1 10.95,11.1" fill="#f4f4f5"/>`,

  lang_en: `
    <rect x="2" y="5" width="20" height="14" rx="2.6" fill="#7e7e8a"/>
    <path d="M2 5L22 19M22 5L2 19" stroke="#f4f4f5" stroke-width="2.1"/>
    <path d="M12 5V19M2 12H22" stroke="#f4f4f5" stroke-width="3.2"/>
    <path d="M12 5V19M2 12H22" stroke="#121215" stroke-opacity="0.35" stroke-width="1.2"/>`,
};

export function resolveGlyphKey(raw) {
  const k = String(raw || '').trim().toLowerCase().replace(/-/g, '_');
  if (GLYPH_SVG[k]) return k;
  return 'sparkles';
}

export function tecyIcon(key, size = 16, extraClass = '') {
  const k = resolveGlyphKey(key);
  const body = GLYPH_SVG[k] || GLYPH_SVG.sparkles;
  const cls = extraClass ? `t-ico ${extraClass}` : 't-ico';
  return `<svg class="${cls}" width="${size}" height="${size}" viewBox="0 0 24 24" aria-hidden="true" focusable="false">${body}</svg>`;
}

export const ALL_GLYPH_KEYS = Object.keys(GLYPH_SVG);
