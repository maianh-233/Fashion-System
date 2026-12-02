// Giao diện theo mùa lễ hội: preset (bảng màu + hiệu ứng mặc định) và các hàm tính màu thuần, dùng chung cho
// trang khách (SeasonalTheme) và trang admin (form, xem trước). Backend chỉ lưu mã preset và phần tùy chỉnh.

export const SEASON_PRESETS = {
  TET: {
    label: "Tết Nguyên Đán",
    accent: "#d63a2f",
    effect: "PETALS",
    announcement: "Chúc mừng năm mới — Lì xì đầu năm cho mọi đơn hàng",
    hint: "Đỏ may mắn, hoa mai rơi",
  },
  VALENTINE: {
    label: "Valentine",
    accent: "#e0457b",
    effect: "HEARTS",
    announcement: "Quà tặng Valentine — gói quà miễn phí",
    hint: "Hồng lãng mạn, trái tim bay",
  },
  MID_AUTUMN: {
    label: "Trung thu",
    accent: "#e8892b",
    effect: "LANTERNS",
    announcement: "Rước đèn Trung thu — ưu đãi cho cả gia đình",
    hint: "Cam ấm, đèn lồng",
  },
  CHRISTMAS: {
    label: "Giáng sinh",
    accent: "#2f9e62",
    effect: "SNOW",
    announcement: "Merry Christmas — Bộ sưu tập mùa đông đã lên kệ",
    hint: "Xanh thông, tuyết rơi",
  },
  BLACK_FRIDAY: {
    label: "Black Friday",
    accent: "#f5c518",
    effect: "CONFETTI",
    announcement: "Black Friday — Giảm sâu chỉ trong cuối tuần này",
    hint: "Vàng trên nền tối, pháo giấy",
  },
};

export const SEASON_EFFECTS = {
  NONE: { label: "Không hiệu ứng" },
  PETALS: { label: "Hoa mai rơi" },
  SNOW: { label: "Tuyết rơi" },
  HEARTS: { label: "Trái tim bay" },
  LANTERNS: { label: "Đèn lồng" },
  CONFETTI: { label: "Pháo giấy" },
};

const HEX = /^#[0-9a-f]{6}$/i;

export const isHexColor = (value) => HEX.test(String(value || ""));

function toRgb(hex) {
  const n = parseInt(hex.slice(1), 16);
  return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
}

function toHex([r, g, b]) {
  return `#${[r, g, b].map((c) => Math.round(Math.min(255, Math.max(0, c))).toString(16).padStart(2, "0")).join("")}`;
}

/** Trộn màu với trắng (amount > 0) hoặc đen (amount < 0), amount trong [-1, 1]. */
export function shade(hex, amount) {
  const target = amount >= 0 ? 255 : 0;
  const t = Math.abs(amount);
  return toHex(toRgb(hex).map((c) => c + (target - c) * t));
}

/** Độ sáng tương đối theo WCAG. */
export function luminance(hex) {
  const [r, g, b] = toRgb(hex).map((c) => {
    const s = c / 255;
    return s <= 0.03928 ? s / 12.92 : ((s + 0.055) / 1.055) ** 2.4;
  });
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}

export function contrast(a, b) {
  const [hi, lo] = [luminance(a), luminance(b)].sort((x, y) => y - x);
  return (hi + 0.05) / (lo + 0.05);
}

/** Chữ trên nền màu nhấn: đen hoặc trắng, chọn cái tương phản hơn. */
export const onColor = (hex) => (contrast(hex, "#111111") >= contrast(hex, "#ffffff") ? "#111111" : "#ffffff");

/** Làm tối / sáng dần tới khi đạt tương phản tối thiểu với nền, để màu nhấn vẫn đọc được khi làm chữ. */
export function readableOn(hex, background, minimum = 4.5) {
  const darken = luminance(background) > 0.5;
  let color = hex;
  for (let step = 1; step <= 10 && contrast(color, background) < minimum; step += 1) {
    color = shade(hex, darken ? -0.08 * step : 0.08 * step);
  }
  return color;
}

/**
 * Biến CSS cho cả chế độ tối và sáng từ một màu nhấn. Nền tham chiếu khớp --shop-* trong index.css
 * (tối #121214, sáng #fffdf9), để chữ màu nhấn vẫn đạt tương phản AA.
 */
export function seasonVariables(accentHex) {
  const accent = isHexColor(accentHex) ? accentHex.toLowerCase() : SEASON_PRESETS.TET.accent;
  const [r, g, b] = toRgb(accent);
  const darkText = readableOn(accent, "#121214");
  const lightText = readableOn(accent, "#fffdf9");
  return {
    dark: {
      "--shop-accent": darkText,
      "--shop-accent-strong": shade(darkText, 0.18),
      "--shop-accent-soft": `rgb(${r} ${g} ${b} / 14%)`,
      "--shop-on-accent": onColor(darkText),
      "--season-fill": accent,
      "--season-on-fill": onColor(accent),
    },
    light: {
      "--shop-accent": lightText,
      "--shop-accent-strong": shade(lightText, -0.15),
      "--shop-accent-soft": `rgb(${r} ${g} ${b} / 12%)`,
      "--shop-on-accent": onColor(lightText),
      "--season-fill": accent,
      "--season-on-fill": onColor(accent),
    },
  };
}

/** Theme hiệu lực = preset + phần tùy chỉnh (màu nhấn, hiệu ứng). Trả về null với dữ liệu không hợp lệ. */
export function resolveSeason(theme) {
  const preset = theme && SEASON_PRESETS[theme.preset];
  if (!preset) return null;
  const effect = SEASON_EFFECTS[theme.effect] ? theme.effect : preset.effect;
  return {
    id: theme.id || "preview",
    preset: theme.preset,
    name: theme.name || preset.label,
    accent: isHexColor(theme.accentColor) ? theme.accentColor.toLowerCase() : preset.accent,
    effect,
    announcementText: theme.announcementText || null,
    announcementLink: theme.announcementLink || null,
    decorImageUrl: theme.decorImageUrl || null,
  };
}

/** Khối CSS gán biến cho vỏ trang khách khi có theme; phạm vi .customer-shell để trang admin không bị đổi màu. */
export function seasonCss(accent) {
  const vars = seasonVariables(accent);
  const block = (entries) => Object.entries(entries).map(([k, v]) => `${k}: ${v};`).join(" ");
  return `.customer-shell[data-season] { ${block(vars.dark)} }\n`
    + `html[data-theme="light"] .customer-shell[data-season] { ${block(vars.light)} }`;
}

/** Link an toàn cho trang khách: nội bộ (/...) hoặc https; còn lại bỏ. Khớp kiểm tra ở backend. */
export function safeHref(link) {
  const value = String(link || "").trim();
  if (/^\/(?!\/)/.test(value) || value === "/") return { href: value, external: false };
  if (/^https:\/\/\S+$/.test(value)) return { href: value, external: true };
  return null;
}
