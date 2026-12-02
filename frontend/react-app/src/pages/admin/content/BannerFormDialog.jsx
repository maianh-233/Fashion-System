import { useState } from "react";
import { Monitor, Smartphone } from "lucide-react";
import AdminDialog, { AdminDialogBody, AdminDialogFooter, AdminDialogHeader } from "../../../components/admin/common/AdminDialog";
import { ErrorText, Field, btnGhost, btnPrimary, control, textarea } from "../../../components/admin/recruitment/RecruitmentUi";
import HeroSlider from "../../../components/customer/HeroSlider";
import { PromoBannerCard } from "../../../components/customer/PromoBannerStrip";
import { contentApi } from "../../../api/admin/contentApi";
import { CampaignSelect, ImageField } from "./ContentParts";
import {
  PLACEMENTS, TEXT_TONES, bannerPayload, bannerPreviewSlide, bannerToForm, emptyBannerForm, validateBannerForm,
} from "./contentLogic";

/** Xem trước banner bằng chính component của trang khách. */
function BannerPreview({ form }) {
  const [device, setDevice] = useState("desktop");
  const mobile = device === "mobile";
  const payload = bannerPayload(form);
  return (
    <div className="space-y-2">
      <div className="flex items-center justify-between gap-2">
        <span className="text-xs font-medium text-zinc-400">Xem trước</span>
        <div className="flex gap-1" role="group" aria-label="Thiết bị xem trước">
          {[["desktop", Monitor, "Máy tính"], ["mobile", Smartphone, "Điện thoại"]].map(([key, Icon, label]) => (
            <button key={key} type="button" aria-pressed={device === key} onClick={() => setDevice(key)}
              className={`inline-flex items-center gap-1.5 rounded-lg border px-2 py-1 text-xs ${device === key ? "border-amber-400 text-amber-200" : "border-zinc-700 text-zinc-400"}`}>
              <Icon size={13} />{label}
            </button>
          ))}
        </div>
      </div>
      <div className={`customer-shell mx-auto overflow-hidden rounded-xl border border-zinc-800 ${mobile ? "max-w-[390px]" : ""}`}
        style={{ pointerEvents: "none" }} inert="">
        {form.placement === "HOME_HERO"
          ? (
            <div className="[&_.home-hero]:h-[22rem]">
              <HeroSlider
                slides={[{ ...bannerPreviewSlide(form), image: mobile ? (form.mobileImage?.url || form.image?.url || null) : form.image?.url || null, mobileImage: null }]}
                currentIndex={0} onNext={() => {}} onPrev={() => {}} decorImageUrl={null} />
            </div>
          )
          : payload.imageUrl
            ? <div className="p-3"><PromoBannerCard banner={{ ...payload, id: "preview", imageUrl: mobile ? (payload.mobileImageUrl || payload.imageUrl) : payload.imageUrl, mobileImageUrl: null, linkUrl: null }} /></div>
            : <p className="p-6 text-center text-xs text-zinc-500">Tải ảnh lên để xem trước.</p>}
      </div>
      <p className="text-xs text-zinc-500">Bản xem trước gần đúng; trên trang khách khung chữ tự co theo độ rộng màn hình.</p>
    </div>
  );
}

/** Tạo / sửa banner (chỉ khi Nháp hoặc Bị từ chối). Lưu xong vẫn là Nháp, cần gửi duyệt. */
export default function BannerFormDialog({ banner, defaultPlacement, onClose, onSaved }) {
  const creating = !banner;
  const [form, setForm] = useState(() => (creating ? emptyBannerForm(new Date(), defaultPlacement || "HOME_HERO") : bannerToForm(banner)));
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const set = (key) => (event) => setForm((f) => ({ ...f, [key]: event.target.value }));
  const setValue = (key) => (value) => setForm((f) => ({ ...f, [key]: value }));
  const hero = form.placement === "HOME_HERO";

  const submit = async (event) => {
    event.preventDefault();
    const problem = validateBannerForm(form);
    if (problem) return setError(problem);
    setSaving(true);
    setError("");
    try {
      const body = bannerPayload(form);
      onSaved(creating ? await contentApi.banners.create(body) : await contentApi.banners.update(banner.id, body));
    } catch (e) {
      setError(e.message);
      setSaving(false);
    }
  };

  return (
    <AdminDialog onClose={onClose} size="xl" closeOnBackdrop={false}>
      <form onSubmit={submit}>
        <AdminDialogHeader title={creating ? "Tạo banner" : "Sửa banner"}
          description="Banner lưu ở trạng thái Nháp. Gửi duyệt để Admin đăng lên trang khách trong khung thời gian đã chọn." onClose={onClose} />
        <AdminDialogBody className="grid gap-6 lg:grid-cols-2">
          <div className="space-y-4">
            <Field label="Vị trí hiển thị" required hint={PLACEMENTS[form.placement]?.hint}>
              <select className={control} value={form.placement} onChange={set("placement")}>
                {Object.entries(PLACEMENTS).map(([value, p]) => <option key={value} value={value}>{p.label}</option>)}
              </select>
            </Field>
            <Field label="Dòng nhỏ phía trên" hint="Ví dụ: Bộ sưu tập Tết 2027">
              <input className={control} value={form.eyebrow} maxLength={80} onChange={set("eyebrow")} />
            </Field>
            <Field label="Tiêu đề" required>
              <input className={control} value={form.title} maxLength={150} onChange={set("title")} placeholder="Ví dụ: Diện Tết rạng rỡ" />
            </Field>
            <Field label="Mô tả ngắn">
              <textarea className={textarea} rows={2} value={form.description} maxLength={500} onChange={set("description")} />
            </Field>
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Chữ trên nút">
                <input className={control} value={form.ctaLabel} maxLength={40} onChange={set("ctaLabel")} placeholder="Mua ngay" />
              </Field>
              <Field label="Đường dẫn" hint="/products?… hoặc https://…">
                <input className={control} value={form.linkUrl} maxLength={500} onChange={set("linkUrl")} placeholder="/promotions" />
              </Field>
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Bắt đầu" required>
                <input type="datetime-local" className={control} value={form.startsAt} onChange={set("startsAt")} />
              </Field>
              <Field label="Kết thúc" required>
                <input type="datetime-local" className={control} value={form.endsAt} min={form.startsAt || undefined} onChange={set("endsAt")} />
              </Field>
            </div>
            <div className="grid gap-4 sm:grid-cols-2">
              <Field label="Màu chữ">
                <select className={control} value={form.textTone} onChange={set("textTone")}>
                  {Object.entries(TEXT_TONES).map(([value, t]) => <option key={value} value={value}>{t.label}</option>)}
                </select>
              </Field>
              <Field label="Thứ tự" hint="Số nhỏ hiện trước">
                <input type="number" min="0" max="999" step="1" className={control} value={form.sortOrder} onChange={set("sortOrder")} />
              </Field>
            </div>
            <CampaignSelect value={form.campaignId} current={banner?.campaign} onChange={setValue("campaignId")} />
          </div>
          <div className="space-y-4">
            <div className="grid gap-4 sm:grid-cols-2">
              <ImageField kind="BANNER" label="Ảnh banner (bắt buộc khi gửi duyệt)" value={form.image} onChange={setValue("image")}
                aspect={hero ? "aspect-[12/5]" : "aspect-[3/1]"} />
              <ImageField kind="BANNER" label="Ảnh cho điện thoại (tùy chọn)" value={form.mobileImage} onChange={setValue("mobileImage")}
                aspect="aspect-[4/5]" hint="Bỏ trống thì dùng ảnh banner" />
            </div>
            <BannerPreview form={form} />
          </div>
          <div className="lg:col-span-2"><ErrorText>{error}</ErrorText></div>
        </AdminDialogBody>
        <AdminDialogFooter>
          <button type="button" className={btnGhost} onClick={onClose}>Hủy</button>
          <button type="submit" className={btnPrimary} disabled={saving}>{saving ? "Đang lưu…" : creating ? "Tạo banner" : "Lưu thay đổi"}</button>
        </AdminDialogFooter>
      </form>
    </AdminDialog>
  );
}
