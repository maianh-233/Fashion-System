import "./seasonDecor.css";

// Đồ trang trí vẽ sẵn cho từng mùa (SVG nội tuyến, không cần tải ảnh): đặt trong banner trang chủ, dải thông báo
// và lớp hiệu ứng toàn trang. Tất cả aria-hidden và không nhận chuột, nên không cản thao tác của khách.

// ------------------------------------------------------------------ hình cơ bản

/** Bông hoa 5 cánh (mai vàng / đào hồng). */
export function Blossom({ petal = "#f6c445", center = "#e07b16", size = 24, className = "" }) {
  return (
    <svg viewBox="-12 -12 24 24" width={size} height={size} className={className} aria-hidden="true">
      {[0, 72, 144, 216, 288].map((deg) => (
        <ellipse key={deg} cx="0" cy="-5.6" rx="4.4" ry="5.8" fill={petal} transform={`rotate(${deg})`} />
      ))}
      <circle r="2.6" fill={center} />
      {[0, 60, 120, 180, 240, 300].map((deg) => (
        <circle key={deg} cx="0" cy="-3.6" r="0.7" fill="#9a3b0b" transform={`rotate(${deg})`} />
      ))}
    </svg>
  );
}

function Heart({ size = 22, from = "#ff8fb1", to = "#e0245e", id = "h" }) {
  return (
    <svg viewBox="0 0 32 29" width={size} height={size} aria-hidden="true">
      <defs>
        <linearGradient id={`season-heart-${id}`} x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor={from} />
          <stop offset="1" stopColor={to} />
        </linearGradient>
      </defs>
      <path d="M16 28.5S1 19.6 1 9.3A7.9 7.9 0 0 1 16 5.4a7.9 7.9 0 0 1 15 3.9C31 19.6 16 28.5 16 28.5Z" fill={`url(#season-heart-${id})`} />
      <ellipse cx="9" cy="8.5" rx="3" ry="2" fill="#fff" opacity="0.35" transform="rotate(-30 9 8.5)" />
    </svg>
  );
}

/** Trái tim treo trên sợi dây, dùng như đèn lồng của Valentine. */
function HangingHeart({ size, length, id, light = false }) {
  return (
    <span className="season-hanging-heart">
      <span style={{ height: length }} />
      <Heart size={size} id={`hang-${id}`} from={light ? "#ffd1de" : "#ff8fb1"} to={light ? "#ff6f98" : "#e0245e"} />
    </span>
  );
}

function Snowflake({ size = 18 }) {
  return (
    <svg viewBox="-10 -10 20 20" width={size} height={size} aria-hidden="true">
      {[0, 60, 120].map((deg) => (
        <g key={deg} transform={`rotate(${deg})`} stroke="#fff" strokeWidth="1.3" strokeLinecap="round">
          <line x1="0" y1="-9" x2="0" y2="9" />
          <line x1="0" y1="-6" x2="-2.6" y2="-8.4" /><line x1="0" y1="-6" x2="2.6" y2="-8.4" />
          <line x1="0" y1="6" x2="-2.6" y2="8.4" /><line x1="0" y1="6" x2="2.6" y2="8.4" />
        </g>
      ))}
    </svg>
  );
}

/** Đèn lồng đỏ Tết, tua vàng. */
function RedLantern({ width = 64 }) {
  return (
    <svg viewBox="0 0 64 150" width={width} aria-hidden="true">
      <defs>
        <radialGradient id="season-lantern-red" cx="0.4" cy="0.38" r="0.7">
          <stop offset="0" stopColor="#ff6a4d" />
          <stop offset="0.55" stopColor="#d9261c" />
          <stop offset="1" stopColor="#8f0f0b" />
        </radialGradient>
      </defs>
      <line x1="32" y1="0" x2="32" y2="30" stroke="#d9b45a" strokeWidth="1.6" />
      <rect x="21" y="28" width="22" height="7" rx="2" fill="#e8b93e" />
      <ellipse cx="32" cy="64" rx="29" ry="31" fill="url(#season-lantern-red)" />
      <ellipse cx="32" cy="64" rx="17" ry="31" fill="none" stroke="#f4c75a" strokeOpacity="0.55" strokeWidth="1.3" />
      <ellipse cx="32" cy="64" rx="6" ry="31" fill="none" stroke="#f4c75a" strokeOpacity="0.45" strokeWidth="1.1" />
      <circle cx="32" cy="64" r="10" fill="#f4c75a" opacity="0.92" />
      <g transform="translate(32 64) scale(0.62)">
        {[0, 72, 144, 216, 288].map((deg) => (
          <ellipse key={deg} cx="0" cy="-5.6" rx="4.4" ry="5.8" fill="#d9261c" transform={`rotate(${deg})`} />
        ))}
        <circle r="2.6" fill="#8f0f0b" />
      </g>
      <rect x="21" y="93" width="22" height="7" rx="2" fill="#e8b93e" />
      <circle cx="32" cy="104" r="3" fill="#e8b93e" />
      {[-5, -2.5, 0, 2.5, 5].map((dx) => (
        <line key={dx} x1="32" y1="106" x2={32 + dx} y2="146" stroke="#e8b93e" strokeWidth="1.4" strokeLinecap="round" />
      ))}
    </svg>
  );
}

/** Đèn ông sao Trung thu. */
function StarLantern({ width = 70 }) {
  const star = "M35 6 43.5 27.5 66 28.5 48.5 42.5 54.5 64.5 35 52 15.5 64.5 21.5 42.5 4 28.5 26.5 27.5Z";
  return (
    <svg viewBox="0 0 70 120" width={width} aria-hidden="true">
      <defs>
        <radialGradient id="season-star-fill" cx="0.5" cy="0.45" r="0.6">
          <stop offset="0" stopColor="#ffe27a" />
          <stop offset="0.6" stopColor="#ff9a2e" />
          <stop offset="1" stopColor="#d4401b" />
        </radialGradient>
      </defs>
      <line x1="35" y1="-40" x2="35" y2="8" stroke="#c9a14a" strokeWidth="1.5" />
      <g transform="translate(0 10)">
        <path d={star} fill="url(#season-star-fill)" stroke="#fff3c4" strokeWidth="1.5" strokeLinejoin="round" />
        <circle cx="35" cy="38" r="6" fill="#fff6d0" opacity="0.85" />
        {[-8, 0, 8].map((dx) => (
          <path key={dx} d={`M${35 + dx} 66 q${dx / 2} 18 ${dx / 3} 34`} stroke="#ff7a3d" strokeWidth="2" fill="none" strokeLinecap="round" />
        ))}
      </g>
    </svg>
  );
}

/** Cành mai vàng (hoặc đào) vắt từ góc. */
function BlossomBranch({ petal = "#f6c445", center = "#e07b16" }) {
  const flowers = [[148, 30, 30], [118, 52, 22], [92, 40, 26], [64, 70, 20], [168, 74, 24], [40, 92, 16], [132, 92, 18]];
  const buds = [[106, 22], [76, 58], [154, 54], [52, 84]];
  return (
    <svg viewBox="0 0 200 130" className="season-branch" aria-hidden="true">
      <path d="M200 6C160 14 130 30 108 48S70 82 30 104" stroke="#5a3a24" strokeWidth="5" fill="none" strokeLinecap="round" />
      <path d="M140 26c8 14 18 30 34 46M108 48c-6-14-4-24 2-30M70 80c-4 6-6 12-4 20" stroke="#5a3a24" strokeWidth="3" fill="none" strokeLinecap="round" />
      {buds.map(([x, y]) => <circle key={`${x}-${y}`} cx={x} cy={y} r="3.2" fill={petal} stroke={center} strokeWidth="0.8" />)}
      {flowers.map(([x, y, s]) => (
        <g key={`${x}-${y}`} transform={`translate(${x - s / 2} ${y - s / 2})`}>
          <Blossom size={s} petal={petal} center={center} />
        </g>
      ))}
    </svg>
  );
}

/** Cành thông Noel: lá kim tỏa thành chùm dọc cành chính và hai nhánh phụ, nơ đỏ và quả châu. */
function PineBranch() {
  // Điểm trên cành: [x, y, hướng cành (độ)].
  const nodes = [];
  const along = (x0, y0, x1, y1, n, size) => {
    const angle = (Math.atan2(y1 - y0, x1 - x0) * 180) / Math.PI;
    for (let i = 0; i <= n; i += 1) {
      const t = i / n;
      nodes.push([x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, angle, size * (1 - 0.45 * t)]);
    }
  };
  along(204, 4, 40, 96, 26, 19);
  along(150, 34, 128, 86, 8, 13);
  along(96, 64, 60, 50, 6, 12);
  const greens = ["#1d6b40", "#2a8a55", "#165a35", "#33a062"];
  return (
    <svg viewBox="0 0 210 130" className="season-branch" aria-hidden="true">
      <path d="M204 4 40 96M150 34l-22 52M96 64 60 50" stroke="#5a3a24" strokeWidth="3.4" fill="none" strokeLinecap="round" />
      {nodes.map(([x, y, angle, len], i) => (
        <g key={i} transform={`translate(${x} ${y}) rotate(${angle + 180})`} strokeLinecap="round">
          {[-70, -52, -34, -16, 16, 34, 52, 70].map((spread, j) => (
            <line key={spread} x1="0" y1="0" x2={len * Math.cos((spread * Math.PI) / 180)} y2={len * Math.sin((spread * Math.PI) / 180)}
              stroke={greens[(i + j) % 4]} strokeWidth={2} />
          ))}
        </g>
      ))}
      {[[118, 52, "#d7263d"], [80, 80, "#f4c542"], [150, 92, "#d7263d"], [56, 102, "#3c7be0"]].map(([x, y, c]) => (
        <g key={`${x}`}>
          <line x1={x} y1={y - 14} x2={x} y2={y} stroke="#d9b45a" strokeWidth="1" />
          <rect x={x - 2.5} y={y - 2} width="5" height="3" rx="1" fill="#d9b45a" />
          <circle cx={x} cy={y + 7} r="7.5" fill={c} />
          <circle cx={x - 2.5} cy={y + 4.5} r="2" fill="#fff" opacity="0.55" />
        </g>
      ))}
      <g transform="translate(176 24)">
        <path d="M0 0C-16-14-26-2-14 6Z" fill="#c8102e" />
        <path d="M0 0C16-14 26-2 14 6Z" fill="#c8102e" />
        <path d="M0 0-8 22-2 18 2 24 4 0Z" fill="#a50d26" />
        <path d="M0 0 9 21 3 18 1 24Z" fill="#c8102e" />
        <circle r="4" fill="#e0213f" />
      </g>
    </svg>
  );
}

// ------------------------------------------------------------------ banner trang chủ

/** Lời chúc / khẩu hiệu lớn trên banner theo mùa. */
const GREETINGS = {
  TET: ["Xuân an khang", "Chúc Mừng Năm Mới"],
  CHRISTMAS: ["Mùa lễ hội", "Merry Christmas"],
  VALENTINE: ["14 tháng 2", "Happy Valentine"],
  MID_AUTUMN: ["Rằm tháng Tám", "Trung Thu Đoàn Viên"],
  BLACK_FRIDAY: ["Chỉ cuối tuần này", "BLACK FRIDAY"],
};

const BULB_COLORS = ["#ff4d4d", "#ffd23f", "#3ddc84", "#4dabff"];

/**
 * Trang trí banner theo mùa: ánh màu nền + đồ trang trí treo / ở góc. Ảnh trang trí admin tải lên (nếu có)
 * thay cho đồ trang trí ở góc, các chi tiết treo phía trên vẫn giữ.
 */
export function SeasonHeroDecor({ preset, decorImageUrl }) {
  if (!preset) return null;
  const corner = decorImageUrl
    ? <img src={decorImageUrl} alt="" className="season-hero__corner-image" />
    : null;
  return (
    <div className={`season-hero season-hero--${preset.toLowerCase()}`} aria-hidden="true">
      <span className="season-hero__glow" />
      {GREETINGS[preset] && (
        <span className="season-greeting"><small>{GREETINGS[preset][0]}</small>{GREETINGS[preset][1]}</span>
      )}
      {preset === "TET" && (
        <>
          <span className="season-hang season-hang--1"><RedLantern width={58} /></span>
          <span className="season-hang season-hang--2"><RedLantern width={44} /></span>
          <span className="season-hang season-hang--3"><RedLantern width={52} /></span>
          <span className="season-hero__corner">{corner || <BlossomBranch />}</span>
          <span className="season-hero__corner season-hero__corner--left"><BlossomBranch petal="#f7a8c4" center="#c2185b" /></span>
        </>
      )}
      {preset === "MID_AUTUMN" && (
        <>
          <span className="season-moon" />
          <span className="season-hang season-hang--1"><StarLantern width={92} /></span>
          <span className="season-hang season-hang--2"><RedLantern width={46} /></span>
          <span className="season-hang season-hang--3"><StarLantern width={70} /></span>
          {corner && <span className="season-hero__corner">{corner}</span>}
        </>
      )}
      {preset === "CHRISTMAS" && (
        <>
          <span className="season-garland">
            {Array.from({ length: 22 }, (_, i) => (
              <i key={i} style={{ "--bulb": BULB_COLORS[i % 4], animationDelay: `${(i % 4) * 0.45}s`, left: `${2 + i * 4.5}%`, top: `${10 + Math.sin(i * 0.9) * 6}px` }} />
            ))}
          </span>
          <span className="season-hero__corner">{corner || <PineBranch />}</span>
          <svg className="season-snowdrift" viewBox="0 0 1200 40" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0 40V22C60 8 120 26 190 16S320 4 400 18 540 30 620 14 760 6 840 20 980 30 1060 14 1160 10 1200 18V40Z" fill="#eef4fa" />
            <path d="M0 40V28C80 18 150 34 240 24S400 14 480 26 640 36 720 24 880 16 960 28 1110 34 1200 24V40Z" fill="#fff" />
          </svg>
        </>
      )}
      {preset === "VALENTINE" && (
        <>
          <span className="season-hang season-hang--1"><HangingHeart size={46} length={70} id="g1" /></span>
          <span className="season-hang season-hang--2"><HangingHeart size={32} length={40} id="g2" light /></span>
          <span className="season-hang season-hang--3"><HangingHeart size={40} length={56} id="g3" /></span>
          <span className="season-hero__corner season-hearts">
            {corner || (
              <>
                <span style={{ "--d": "0s" }}><Heart size={86} id="c1" /></span>
                <span style={{ "--d": "0.6s" }}><Heart size={52} from="#ffc2d4" to="#ff5c8a" id="c2" /></span>
                <span style={{ "--d": "1.2s" }}><Heart size={34} id="c3" /></span>
              </>
            )}
          </span>
        </>
      )}
      {preset === "BLACK_FRIDAY" && (
        <>
          <span className="season-tape" data-text="BLACK FRIDAY · GIẢM SÂU · CHỈ CUỐI TUẦN NÀY · " />
          {corner && <span className="season-hero__corner">{corner}</span>}
        </>
      )}
    </div>
  );
}

// ------------------------------------------------------------------ biểu tượng nhỏ cho dải thông báo

export function SeasonBarIcon({ preset }) {
  switch (preset) {
    case "TET": return <Blossom size={16} />;
    case "CHRISTMAS": return <Snowflake size={14} />;
    case "VALENTINE": return <Heart size={15} id="bar" />;
    case "MID_AUTUMN": return <span className="season-bar__moon" />;
    case "BLACK_FRIDAY": return <span className="season-bar__tag">SALE</span>;
    default: return null;
  }
}

// ------------------------------------------------------------------ hiệu ứng toàn trang

/** Vị trí, cỡ, tốc độ cố định (không random mỗi lần render) để hiệu ứng ổn định. */
const PARTICLES = Array.from({ length: 22 }, (_, i) => ({
  left: (i * 47 + 5) % 100,
  delay: -((i * 37) % 140) / 10,
  duration: 10 + ((i * 13) % 9),
  scale: 0.6 + ((i * 7) % 6) / 10,
  sway: 2.6 + ((i * 5) % 4) * 0.6,
  drift: ((i % 2) ? 1 : -1) * (16 + ((i * 11) % 30)),
}));

function particleShape(effect, i) {
  switch (effect) {
    case "PETALS":
      return i % 3 === 2 ? <Blossom size={20} petal="#f7a8c4" center="#c2185b" /> : <Blossom size={22} />;
    case "SNOW":
      return i % 4 === 0 ? <Snowflake size={20} /> : <span className={`season-dot season-dot--${i % 3}`} />;
    case "HEARTS":
      return <Heart size={22} id={`p${i % 2}`} from={i % 2 ? "#ffc2d4" : "#ff8fb1"} to={i % 2 ? "#ff5c8a" : "#e0245e"} />;
    case "LANTERNS":
      return <span className="season-sky-lantern" />;
    case "CONFETTI":
      return <span className="season-confetti" />;
    default:
      return null;
  }
}

/** Hạt trang trí rơi / bay, lắc lư; ẩn hoàn toàn khi người dùng bật giảm chuyển động (CSS). */
export function SeasonEffect({ effect }) {
  if (!effect || effect === "NONE") return null;
  const rising = effect === "HEARTS" || effect === "LANTERNS";
  const count = effect === "LANTERNS" ? 12 : PARTICLES.length;
  return (
    <div className={`season-effect season-effect--${effect.toLowerCase()}`} aria-hidden="true">
      {PARTICLES.slice(0, count).map((p, i) => (
        <span key={i} className={`season-effect__fall${rising ? " season-effect__fall--rise" : ""}`}
          style={{ left: `${p.left}%`, animationDelay: `${p.delay}s`, animationDuration: `${p.duration}s`, "--drift": `${p.drift}px` }}>
          <span className="season-effect__sway" style={{ animationDuration: `${p.sway}s` }}>
            <span className="season-effect__shape" style={{ transform: `scale(${p.scale})` }}>{particleShape(effect, i)}</span>
          </span>
        </span>
      ))}
    </div>
  );
}
