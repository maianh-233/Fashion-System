import { useState } from "react";
import { Eye, PenLine, Plus, X } from "lucide-react";
import AdminDialog, { AdminDialogBody, AdminDialogFooter, AdminDialogHeader } from "../../../components/admin/common/AdminDialog";
import { ErrorText, Field, btnGhost, btnPrimary, control, textarea } from "../../../components/admin/recruitment/RecruitmentUi";
import ArticleBody from "../../../components/customer/Article/ArticleBody";
import { contentApi } from "../../../api/admin/contentApi";
import { ARTICLE_CATEGORIES, formatArticleDate, slugify } from "../../../config/articleCategories";
import { CampaignSelect, ImageField } from "./ContentParts";
import ProductPicker from "./ProductPicker";
import RichTextEditor from "./RichTextEditor";
import { articlePayload, articleToForm, emptyArticleForm, htmlText, validateArticleForm, withTitle } from "./contentLogic";

/** Xem trước bài như trang khách (cùng component nội dung). */
function ArticlePreview({ form }) {
  return (
    <div className="customer-shell overflow-hidden rounded-2xl border border-zinc-800">
      <article className="article-page">
        <header className="article-hero">
          <p className="article-eyebrow">{ARTICLE_CATEGORIES[form.category]?.label}</p>
          <h1>{form.title || "Tiêu đề bài viết"}</h1>
          {form.excerpt && <p className="article-hero__excerpt">{form.excerpt}</p>}
          <div className="article-hero__meta">
            {form.authorName && <span>{form.authorName}</span>}
            <span>{formatArticleDate(form.startsAt)}</span>
          </div>
        </header>
        {form.cover?.url && <div className="article-cover"><img src={form.cover.url} alt="" /></div>}
        <div className="article-content"><ArticleBody html={form.bodyHtml} /></div>
      </article>
    </div>
  );
}

/** Tạo / sửa bài viết (chỉ khi Nháp hoặc Bị từ chối). */
export default function ArticleFormDialog({ article, defaultCategory, onClose, onSaved }) {
  const creating = !article;
  const [initial] = useState(() => (creating ? emptyArticleForm(new Date(), defaultCategory || "STYLING_TIPS") : articleToForm(article)));
  const [form, setForm] = useState(initial);
  const [mode, setMode] = useState("edit");
  const [picking, setPicking] = useState(false);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);
  const set = (key) => (event) => setForm((f) => ({ ...f, [key]: event.target.value }));
  const words = htmlText(form.bodyHtml).split(" ").filter(Boolean).length;
  // Đóng khi đang mở hộp chọn sản phẩm (Esc) thì bỏ qua; có thay đổi chưa lưu thì hỏi lại để không mất bài.
  const close = () => {
    if (picking) return;
    if (JSON.stringify(form) !== JSON.stringify(initial) && !window.confirm("Bỏ các thay đổi chưa lưu của bài viết?")) return;
    onClose();
  };

  const submit = async (event) => {
    event.preventDefault();
    const problem = validateArticleForm(form);
    if (problem) return setError(problem);
    setSaving(true);
    setError("");
    try {
      const body = articlePayload(form);
      onSaved(creating ? await contentApi.articles.create(body) : await contentApi.articles.update(article.id, body));
    } catch (e) {
      setError(e.message);
      setSaving(false);
    }
  };

  return (
    <AdminDialog onClose={close} size="full" closeOnBackdrop={false}>
      <form onSubmit={submit}>
        <AdminDialogHeader title={creating ? "Viết bài mới" : "Sửa bài viết"}
          description="Bài lưu ở trạng thái Nháp. Gửi duyệt để Admin đăng; bài tự hiện đúng giờ đăng đã hẹn." onClose={close}>
          <div className="flex gap-1" role="tablist">
            {[["edit", "Soạn", PenLine], ["preview", "Xem trước", Eye]].map(([key, label, Icon]) => (
              <button key={key} type="button" role="tab" aria-selected={mode === key} onClick={() => setMode(key)}
                className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-1.5 text-sm ${mode === key ? "border-amber-400 text-amber-200" : "border-zinc-700 text-zinc-400"}`}>
                <Icon size={14} />{label}
              </button>
            ))}
          </div>
        </AdminDialogHeader>
        <AdminDialogBody>
          {mode === "preview" ? <ArticlePreview form={form} /> : (
            <div className="grid gap-6 xl:grid-cols-[minmax(0,1fr)_22rem]">
              <div className="min-w-0 space-y-4">
                <Field label="Tiêu đề" required>
                  <input className={`${control} text-lg`} value={form.title} maxLength={200}
                    onChange={(e) => setForm((f) => withTitle(f, e.target.value))} placeholder="Ví dụ: 5 cách phối áo dài cách tân cho ngày Tết" />
                </Field>
                <div className="grid gap-4 sm:grid-cols-[12rem_minmax(0,1fr)]">
                  <Field label="Chuyên mục" required>
                    <select className={control} value={form.category} onChange={set("category")}>
                      {Object.entries(ARTICLE_CATEGORIES).map(([value, c]) => <option key={value} value={value}>{c.label}</option>)}
                    </select>
                  </Field>
                  <Field label="Đường dẫn" hint={`/blog/${form.slug || slugify(form.title) || "…"}`}>
                    <input className={control} value={form.slug} maxLength={160}
                      onChange={(e) => setForm((f) => ({ ...f, slug: e.target.value.toLowerCase(), slugTouched: true }))}
                      placeholder="tu-dong-theo-tieu-de" />
                  </Field>
                </div>
                <Field label="Tóm tắt" hint="Hiện dưới tiêu đề và trên thẻ bài. Bỏ trống thì lấy đoạn đầu bài.">
                  <textarea className={textarea} rows={2} value={form.excerpt} maxLength={300} onChange={set("excerpt")} />
                </Field>
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between text-xs text-zinc-400">
                    <span className="font-medium">Nội dung <span className="text-rose-400">*</span></span>
                    <span>{words} từ · khoảng {Math.max(1, Math.ceil(words / 200))} phút đọc</span>
                  </div>
                  <RichTextEditor value={form.bodyHtml} onChange={(html) => setForm((f) => ({ ...f, bodyHtml: html }))} onError={setError} />
                </div>
              </div>

              <aside className="space-y-4">
                <ImageField kind="ARTICLE" label="Ảnh bìa (bắt buộc khi gửi duyệt)" value={form.cover}
                  onChange={(cover) => setForm((f) => ({ ...f, cover }))} aspect="aspect-[16/10]" />
                <Field label="Thời gian đăng" required hint="Chọn giờ trong tương lai để hẹn giờ đăng">
                  <input type="datetime-local" className={control} value={form.startsAt} onChange={set("startsAt")} />
                </Field>
                <Field label="Tự ẩn lúc" hint="Bỏ trống để bài hiển thị mãi">
                  <input type="datetime-local" className={control} value={form.endsAt} min={form.startsAt || undefined} onChange={set("endsAt")} />
                </Field>
                <label className="flex items-start gap-2 text-sm text-zinc-300">
                  <input type="checkbox" className="mt-1" checked={form.featured} onChange={(e) => setForm((f) => ({ ...f, featured: e.target.checked }))} />
                  <span>Bài nổi bật<span className="block text-xs text-zinc-500">Ghim lên đầu trang Tạp chí</span></span>
                </label>
                <CampaignSelect value={form.campaignId} current={article?.campaign} onChange={(campaignId) => setForm((f) => ({ ...f, campaignId }))} />
                <Field label="Tác giả hiển thị">
                  <input className={control} value={form.authorName} maxLength={100} onChange={set("authorName")} placeholder="Lunaria Stylist" />
                </Field>

                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <span className="text-xs font-medium text-zinc-400">Mua theo bài viết ({form.products.length}/12)</span>
                    <button type="button" className={`${btnGhost} px-2 py-1 text-xs`} onClick={() => setPicking(true)}><Plus size={13} />Chọn</button>
                  </div>
                  {form.products.length === 0
                    ? <p className="text-xs text-zinc-500">Sản phẩm hiện cuối bài để khách mua ngay.</p>
                    : (
                      <ul className="space-y-1.5">
                        {form.products.map((p) => (
                          <li key={p.id} className="flex items-center gap-2 rounded-lg border border-zinc-800 p-1.5">
                            <span className="h-9 w-9 shrink-0 overflow-hidden rounded bg-zinc-800">{p.imageUrl && <img src={p.imageUrl} alt="" className="h-full w-full object-cover" />}</span>
                            <span className="min-w-0 flex-1 truncate text-xs text-zinc-200">{p.name}</span>
                            <button type="button" className="rounded p-1 text-zinc-500 hover:text-rose-300" aria-label={`Bỏ ${p.name}`}
                              onClick={() => setForm((f) => ({ ...f, products: f.products.filter((x) => x.id !== p.id) }))}><X size={14} /></button>
                          </li>
                        ))}
                      </ul>
                    )}
                </div>

                <details className="rounded-xl border border-zinc-800 p-3">
                  <summary className="cursor-pointer text-xs font-medium text-zinc-400">SEO (tùy chọn)</summary>
                  <div className="mt-3 space-y-3">
                    <Field label="Tiêu đề SEO" hint={`${form.seoTitle.length}/160 — bỏ trống thì dùng tiêu đề bài`}>
                      <input className={control} value={form.seoTitle} maxLength={160} onChange={set("seoTitle")} />
                    </Field>
                    <Field label="Mô tả SEO" hint={`${form.seoDescription.length}/300 — bỏ trống thì dùng tóm tắt`}>
                      <textarea className={textarea} rows={3} value={form.seoDescription} maxLength={300} onChange={set("seoDescription")} />
                    </Field>
                  </div>
                </details>
              </aside>
            </div>
          )}
          <div className="mt-4"><ErrorText>{error}</ErrorText></div>
        </AdminDialogBody>
        <AdminDialogFooter>
          <button type="button" className={btnGhost} onClick={close}>Hủy</button>
          <button type="submit" className={btnPrimary} disabled={saving}>{saving ? "Đang lưu…" : creating ? "Lưu nháp" : "Lưu thay đổi"}</button>
        </AdminDialogFooter>
      </form>
      {picking && (
        <ProductPicker title="Sản phẩm gợi ý cuối bài" multiple selected={form.products} onClose={() => setPicking(false)}
          onConfirm={(products) => { setForm((f) => ({ ...f, products })); setPicking(false); }} />
      )}
    </AdminDialog>
  );
}
