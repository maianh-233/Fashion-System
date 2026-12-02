import { useState } from "react";
import { ExternalLink } from "lucide-react";
import AdminDialog, { AdminDialogBody, AdminDialogFooter, AdminDialogHeader } from "../../../components/admin/common/AdminDialog";
import { ErrorText, Field, btnGhost, btnPrimary, control } from "../../../components/admin/recruitment/RecruitmentUi";
import { SEASON_EFFECTS, SEASON_PRESETS, contrast, seasonVariables } from "../../../config/seasonalThemes";
import { contentApi } from "../../../api/admin/contentApi";
import { CampaignSelect, ImageField } from "./ContentParts";
import { applyPreset, emptyThemeForm, themePayload, themePreviewData, themeToForm, validateThemeForm } from "./contentLogic";
import { openThemePreview } from "./themePreview";

/** Mẫu nhỏ: dải thông báo, nút và chữ màu nhấn trên nền tối / sáng. */
export function ThemeSwatch({ accent, announcement, decorImageUrl }) {
  const vars = seasonVariables(accent);
  return (
    <div className="grid gap-2 sm:grid-cols-2">
      {[["Nền tối", vars.dark, "#121214", "#f6f3ee"], ["Nền sáng", vars.light, "#fffdf9", "#111111"]].map(([label, v, bg, fg]) => (
        <div key={label} className="overflow-hidden rounded-xl border border-zinc-700" style={{ background: bg, color: fg }}>
          <div className="px-3 py-1.5 text-center text-[11px] font-semibold" style={{ background: v["--season-fill"], color: v["--season-on-fill"] }}>
            {announcement || "Dải thông báo"}
          </div>
          <div className="relative space-y-2 p-3">
            {decorImageUrl && <img src={decorImageUrl} alt="" className="absolute right-2 top-2 h-10 w-10 object-contain" />}
            <p className="text-[10px] uppercase tracking-widest" style={{ color: v["--shop-accent"] }}>{label}</p>
            <p className="font-serif text-lg leading-tight">Bộ sưu tập mới</p>
            <span className="inline-block rounded-md px-2.5 py-1 text-xs font-bold" style={{ background: v["--season-fill"], color: v["--season-on-fill"] }}>Mua ngay</span>
          </div>
        </div>
      ))}
    </div>
  );
}

/** Tạo / sửa giao diện mùa lễ hội (chỉ khi Nháp hoặc Bị từ chối). */
export default function ThemeFormDialog({ theme, onClose, onSaved }) {
  const creating = !theme;
  const [form, setForm] = useState(() => (creating ? emptyThemeForm() : themeToForm(theme)));
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const set = (key) => (event) => setForm((f) => ({ ...f, [key]: event.target.value }));
  const accent = form.customAccent ? form.accentColor : SEASON_PRESETS[form.preset]?.accent;
  const lowContrast = accent && /^#[0-9a-f]{6}$/i.test(accent) && contrast(accent, "#fffdf9") < 1.6;

  const submit = async (event) => {
    event.preventDefault();
    const problem = validateThemeForm(form);
    if (problem) return setError(problem);
    setSaving(true);
    setError("");
    try {
      const body = themePayload(form);
      onSaved(creating ? await contentApi.themes.create(body) : await contentApi.themes.update(theme.id, body));
    } catch (e) {
      setError(e.message);
      setSaving(false);
    }
  };

  return (
    <AdminDialog onClose={onClose} size="xl" closeOnBackdrop={false}>
      <form onSubmit={submit}>
        <AdminDialogHeader title={creating ? "Tạo giao diện mùa lễ hội" : "Sửa giao diện mùa lễ hội"}
          description="Chọn mẫu có sẵn rồi chỉnh màu, hiệu ứng, dải thông báo. Sau khi duyệt, trang khách tự đổi giao diện trong khung thời gian đã chọn."
          onClose={onClose} />
        <AdminDialogBody className="grid gap-6 lg:grid-cols-2">
          <div className="space-y-4">
            <fieldset className="space-y-1.5">
              <legend className="text-xs font-medium text-zinc-400">Mẫu giao diện <span className="text-rose-400">*</span></legend>
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                {Object.entries(SEASON_PRESETS).map(([key, p]) => (
                  <button key={key} type="button" aria-pressed={form.preset === key} onClick={() => setForm((f) => applyPreset(f, key))}
                    className={`rounded-xl border p-2.5 text-left ${form.preset === key ? "border-amber-400 bg-amber-500/10" : "border-zinc-700 hover:border-zinc-500"}`}>
                    <span className="mb-1.5 block h-2 rounded-full" style={{ background: p.accent }} />
                    <span className="block text-sm font-semibold text-zinc-100">{p.label}</span>
                    <span className="block text-[11px] text-zinc-500">{p.hint}</span>
                  </button>
                ))}
              </div>
            </fieldset>
            <Field label="Tên giao diện" required hint="Chỉ hiện trong trang quản trị và dải xem trước">
              <input className={control} value={form.name} maxLength={120} onChange={set("name")} />
            </Field>
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Màu nhấn">
                <div className="flex items-center gap-2">
                  <input type="checkbox" checked={form.customAccent} aria-label="Tự chọn màu nhấn"
                    onChange={(e) => setForm((f) => ({ ...f, customAccent: e.target.checked, accentColor: e.target.checked ? f.accentColor : SEASON_PRESETS[f.preset].accent }))} />
                  <input type="color" className="h-9 w-12 cursor-pointer rounded border border-zinc-700 bg-transparent disabled:opacity-40"
                    value={accent || "#d63a2f"} disabled={!form.customAccent} onChange={set("accentColor")} aria-label="Màu nhấn" />
                  <span className="text-xs text-zinc-400">{form.customAccent ? accent : "Theo mẫu"}</span>
                </div>
              </Field>
              <Field label="Hiệu ứng trang trí" hint="Tự tắt khi khách bật giảm chuyển động">
                <select className={control} value={form.effect} onChange={set("effect")}>
                  {Object.entries(SEASON_EFFECTS).map(([value, e]) => <option key={value} value={value}>{e.label}</option>)}
                </select>
              </Field>
            </div>
            {lowContrast && <p className="text-xs text-amber-300">Màu rất nhạt: hệ thống tự làm đậm khi dùng làm chữ trên nền sáng, nhưng nút và dải thông báo có thể khó nhìn.</p>}
            <Field label="Dải thông báo đầu trang" hint="Bỏ trống để không hiện dải thông báo">
              <input className={control} value={form.announcementText} maxLength={200} onChange={set("announcementText")} />
            </Field>
            <Field label="Đường dẫn của dải thông báo" hint="/promotions hoặc https://…">
              <input className={control} value={form.announcementLink} maxLength={500} onChange={set("announcementLink")} />
            </Field>
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Bắt đầu" required>
                <input type="datetime-local" className={control} value={form.startsAt} onChange={set("startsAt")} />
              </Field>
              <Field label="Kết thúc" required>
                <input type="datetime-local" className={control} value={form.endsAt} min={form.startsAt || undefined} onChange={set("endsAt")} />
              </Field>
            </div>
            <CampaignSelect value={form.campaignId} current={theme?.campaign} onChange={(campaignId) => setForm((f) => ({ ...f, campaignId }))} />
          </div>
          <div className="space-y-4">
            <ImageField kind="THEME" label="Ảnh trang trí (tùy chọn)" value={form.decorImage}
              onChange={(value) => setForm((f) => ({ ...f, decorImage: value }))} aspect="aspect-square max-w-[10rem]"
              hint="PNG nền trong suốt (cành mai, đèn lồng, nón Noel…), hiện ở góc banner trang chủ." />
            <div className="space-y-2">
              <span className="text-xs font-medium text-zinc-400">Xem nhanh</span>
              <ThemeSwatch accent={accent} announcement={form.announcementText} decorImageUrl={form.decorImage?.url} />
            </div>
            <button type="button" className={btnGhost} onClick={() => {
              const problem = validateThemeForm(form);
              if (problem) return setError(problem);
              openThemePreview(themePreviewData(form));
            }}>
              <ExternalLink size={15} />Xem trước trên trang khách
            </button>
          </div>
          <div className="lg:col-span-2"><ErrorText>{error}</ErrorText></div>
        </AdminDialogBody>
        <AdminDialogFooter>
          <button type="button" className={btnGhost} onClick={onClose}>Hủy</button>
          <button type="submit" className={btnPrimary} disabled={saving}>{saving ? "Đang lưu…" : creating ? "Tạo giao diện" : "Lưu thay đổi"}</button>
        </AdminDialogFooter>
      </form>
    </AdminDialog>
  );
}
