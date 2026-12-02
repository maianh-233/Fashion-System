import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { Eye, ImagePlus, Loader2, Megaphone, MousePointerClick, Trash2 } from "lucide-react";
import { ErrorText, Field, ReasonDialog, btnDanger, btnGhost, btnPrimary, control } from "../../../components/admin/recruitment/RecruitmentUi";
import { CONTENT_TYPES, formatCount, formatCtr } from "./contentLogic";
import { contentApi } from "../../../api/admin/contentApi";

const MAX_BYTES = 5 * 1024 * 1024;
const ACCEPT = "image/jpeg,image/png,image/webp";

/** Ô chọn ảnh: tải lên ngay khi chọn, trả {url, publicId} qua onChange. */
export function ImageField({ kind, value, onChange, label, hint, aspect = "aspect-[12/5]" }) {
  const input = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  const pick = async (event) => {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;
    if (!ACCEPT.split(",").includes(file.type)) return setError("Chỉ nhận ảnh JPG, PNG hoặc WebP");
    if (file.size > MAX_BYTES) return setError("Ảnh tối đa 5 MB");
    setError("");
    setUploading(true);
    try {
      onChange(await contentApi.uploadImage(kind, file));
    } catch (e) {
      setError(e.message);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="space-y-1.5">
      <span className="text-xs font-medium text-zinc-400">{label}</span>
      <div className={`relative overflow-hidden rounded-xl border border-dashed border-zinc-700 bg-zinc-950 ${aspect}`}>
        {value?.url
          ? <img src={value.url} alt="" className="h-full w-full object-cover" />
          : <div className="flex h-full items-center justify-center text-xs text-zinc-500">Chưa có ảnh</div>}
        {uploading && <div className="absolute inset-0 flex items-center justify-center bg-black/60"><Loader2 className="animate-spin text-zinc-200" /></div>}
      </div>
      <div className="flex flex-wrap gap-2">
        <button type="button" className={btnGhost} disabled={uploading} onClick={() => input.current?.click()}>
          <ImagePlus size={15} />{value?.url ? "Đổi ảnh" : "Tải ảnh lên"}
        </button>
        {value?.url && (
          <button type="button" className={btnGhost} disabled={uploading} onClick={() => onChange(null)}>
            <Trash2 size={15} />Bỏ ảnh
          </button>
        )}
      </div>
      <input ref={input} type="file" accept={ACCEPT} className="hidden" onChange={pick} />
      {hint && <span className="block text-xs text-zinc-500">{hint}</span>}
      <ErrorText>{error}</ErrorText>
    </div>
  );
}

/**
 * Nút thao tác duyệt theo {@code item.actions} do backend tính: gửi duyệt, rút lại, duyệt, từ chối, gỡ, xóa.
 * {@code api} là contentApi.banners hoặc contentApi.themes; onChanged nhận bản ghi mới (null khi đã xóa).
 */
export function WorkflowActions({ api, item, label, onChanged, onEdit, extra }) {
  const [dialog, setDialog] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const a = item.actions || {};

  const run = async (action) => {
    setBusy(true);
    setError("");
    try {
      onChanged(await action());
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const remove = () => {
    if (!window.confirm(`Xóa ${label} “${item.title || item.name}”? Không khôi phục được.`)) return;
    run(async () => { await api.remove(item.id); return null; });
  };

  return (
    <div className="space-y-2">
      <div className="flex flex-wrap gap-2">
        {extra}
        {a.edit && <button type="button" className={btnGhost} disabled={busy} onClick={onEdit}>Sửa</button>}
        {a.submit && <button type="button" className={btnGhost} disabled={busy} onClick={() => run(() => api.submit(item.id))}>Gửi duyệt</button>}
        {a.withdraw && <button type="button" className={btnGhost} disabled={busy} onClick={() => run(() => api.withdraw(item.id))}>Rút lại</button>}
        {a.approve && (
          <button type="button" className={btnPrimary} disabled={busy} onClick={() => run(() => api.approve(item.id))}>
            {item.workflow.status === "DRAFT" ? "Duyệt & đăng" : "Duyệt"}
          </button>
        )}
        {a.reject && <button type="button" className={`${btnDanger} px-3 py-2`} disabled={busy} onClick={() => setDialog("reject")}>Từ chối</button>}
        {a.unpublish && <button type="button" className={`${btnDanger} px-3 py-2`} disabled={busy} onClick={() => setDialog("unpublish")}>Gỡ xuống</button>}
        {a.delete && <button type="button" className={`${btnDanger} px-3 py-2`} disabled={busy} onClick={remove}>Xóa</button>}
      </div>
      <ErrorText>{error}</ErrorText>
      {dialog === "reject" && (
        <ReasonDialog title={`Từ chối ${label}`} description="Người soạn sẽ thấy lý do và sửa lại trước khi gửi duyệt lần nữa."
          confirmText="Từ chối" danger onClose={() => setDialog(null)}
          onConfirm={async (reason) => { onChanged(await api.reject(item.id, reason)); setDialog(null); }} />
      )}
      {dialog === "unpublish" && (
        <ReasonDialog title={`Gỡ ${label} khỏi trang khách`} description="Nội dung trở về Nháp; cần duyệt lại để hiển thị."
          confirmText="Gỡ xuống" danger onClose={() => setDialog(null)}
          onConfirm={async (reason) => { onChanged(await api.unpublish(item.id, reason)); setDialog(null); }} />
      )}
    </div>
  );
}

/** Ghi chú duyệt / từ chối / gỡ gần nhất. */
export function DecisionNote({ workflow }) {
  if (!workflow?.decisionNote) return null;
  const tone = workflow.status === "REJECTED" ? "border-rose-500/30 bg-rose-500/10 text-rose-200" : "border-zinc-700 bg-zinc-800/50 text-zinc-300";
  return <p className={`rounded-lg border px-2.5 py-1.5 text-xs ${tone}`}>{workflow.decidedByName ? `${workflow.decidedByName}: ` : ""}{workflow.decisionNote}</p>;
}

// ------------------------------------------------------------------ chiến dịch & hiệu quả

let campaignCache = null;

/** Danh sách chiến dịch dùng chung cho mọi form trong phiên (ít đổi, tải một lần). */
function loadCampaigns() {
  if (!campaignCache) campaignCache = contentApi.campaigns().catch((e) => { campaignCache = null; throw e; });
  return campaignCache;
}

const CAMPAIGN_STATUS_LABEL = { DRAFT: "Nháp", PENDING_APPROVAL: "Chờ duyệt", APPROVED: "Đã duyệt" };

/** Chọn chiến dịch marketing đi kèm nội dung (tùy chọn). Giữ được lựa chọn cũ dù chiến dịch đã ra khỏi danh sách. */
export function CampaignSelect({ value, current, onChange }) {
  const [options, setOptions] = useState([]);
  const [error, setError] = useState("");
  useEffect(() => {
    let alive = true;
    loadCampaigns().then((rows) => { if (alive) setOptions(rows || []); }).catch((e) => { if (alive) setError(e.message); });
    return () => { alive = false; };
  }, []);
  const missing = current && value === current.id && !options.some((o) => o.id === current.id);
  return (
    <Field label="Chiến dịch marketing" hint={error || "Gắn để xem hiệu quả nội dung trong báo cáo chiến dịch"}>
      <select className={control} value={value || ""} onChange={(e) => onChange(e.target.value)}>
        <option value="">Không gắn chiến dịch</option>
        {missing && <option value={current.id}>{current.code} · {current.name}</option>}
        {options.map((o) => (
          <option key={o.id} value={o.id}>{o.code} · {o.name} ({CAMPAIGN_STATUS_LABEL[o.status] || o.status})</option>
        ))}
      </select>
    </Field>
  );
}

/** Dòng số liệu trên thẻ nội dung: lượt xem, click, tỉ lệ click và chiến dịch gắn kèm. */
export function InsightLine({ type, item }) {
  const labels = CONTENT_TYPES[type];
  const views = item.stats?.views || 0;
  const clicks = item.stats?.clicks || 0;
  return (
    <div className="space-y-1 text-xs">
      <p className="flex flex-wrap gap-x-3 gap-y-1 text-zinc-300">
        <span title={labels.views}><Eye size={12} className="mr-1 inline" />{formatCount(views)} {labels.views.toLowerCase()}</span>
        <span title={labels.clicks}><MousePointerClick size={12} className="mr-1 inline" />{formatCount(clicks)} click</span>
        <span title="Tỉ lệ click trên lượt xem">CTR {formatCtr(clicks, views)}</span>
      </p>
      {item.campaign && (
        <p className="truncate text-zinc-500">
          <Megaphone size={12} className="mr-1 inline" />
          <Link to={`/admin/marketing/campaigns/${item.campaign.id}`} className="hover:text-amber-300">{item.campaign.code} · {item.campaign.name}</Link>
        </p>
      )}
    </div>
  );
}
