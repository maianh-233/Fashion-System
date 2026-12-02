import { Suspense, lazy, useEffect, useState } from "react";
import { ExternalLink, Plus, Search, Star } from "lucide-react";
import Pagination from "../../../components/common/Pagination";
import {
  Badge, Empty, ErrorText, Field, Loading, Section, btnGhost, btnPrimary, control, useLoader,
} from "../../../components/admin/recruitment/RecruitmentUi";
import { contentApi } from "../../../api/admin/contentApi";
import { ARTICLE_CATEGORIES } from "../../../config/articleCategories";
import { DecisionNote, InsightLine, WorkflowActions } from "./ContentParts";
import { CONTENT_PHASE, CONTENT_STATUS, formatDateTime } from "./contentLogic";

// Trình soạn TipTap khá nặng: chỉ tải khi mở form, để trang khách không phải tải theo.
const ArticleFormDialog = lazy(() => import("./ArticleFormDialog"));

/** Tab Bài viết: lọc theo chuyên mục / trạng thái / giai đoạn, soạn và duyệt bài. */
export default function ArticleList({ can }) {
  const [filters, setFilters] = useState({ category: "", status: "", phase: "" });
  const [draft, setDraft] = useState("");
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(1);
  const [editing, setEditing] = useState(null);
  const [opening, setOpening] = useState("");

  useEffect(() => {
    const timer = setTimeout(() => { setKeyword(draft.trim()); setPage(1); }, 300);
    return () => clearTimeout(timer);
  }, [draft]);
  const setFilter = (key) => (event) => { setFilters((f) => ({ ...f, [key]: event.target.value })); setPage(1); };
  const { data, error, loading, reload } = useLoader(
    (signal) => contentApi.articles.list({ ...filters, q: keyword, page: page - 1, size: 12 }, { signal }),
    [filters, keyword, page]);
  const rows = data?.content || [];

  // Danh sách không kèm nội dung bài: mở form thì tải chi tiết đầy đủ trước.
  const edit = async (article) => {
    setOpening(article.id);
    try {
      setEditing(await contentApi.articles.detail(article.id));
    } catch (e) {
      window.alert(e.message);
    } finally {
      setOpening("");
    }
  };

  return (
    <div className="space-y-5 [&>*]:min-w-0">
      <Section>
        <div className="flex flex-wrap items-end gap-3">
          <Field label="Tìm kiếm" className="min-w-[14rem] flex-1">
            <div className="relative">
              <Search size={15} className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
              <input className={`${control} pl-9`} value={draft} onChange={(e) => setDraft(e.target.value)} placeholder="Tiêu đề hoặc đường dẫn…" />
            </div>
          </Field>
          <Field label="Chuyên mục" className="min-w-[10rem] flex-1 sm:flex-none">
            <select className={control} value={filters.category} onChange={setFilter("category")}>
              <option value="">Tất cả</option>
              {Object.entries(ARTICLE_CATEGORIES).map(([value, c]) => <option key={value} value={value}>{c.label}</option>)}
            </select>
          </Field>
          <Field label="Trạng thái" className="min-w-[9rem] flex-1 sm:flex-none">
            <select className={control} value={filters.status} onChange={setFilter("status")}>
              <option value="">Tất cả</option>
              {Object.entries(CONTENT_STATUS).map(([value, s]) => <option key={value} value={value}>{s.label}</option>)}
            </select>
          </Field>
          <Field label="Giai đoạn" className="min-w-[9rem] flex-1 sm:flex-none">
            <select className={control} value={filters.phase} onChange={setFilter("phase")}>
              <option value="">Tất cả</option>
              {Object.entries(CONTENT_PHASE).map(([value, p]) => <option key={value} value={value}>{p.label}</option>)}
            </select>
          </Field>
          {can?.canManage && <button type="button" className={`${btnPrimary} ml-auto`} onClick={() => setEditing("new")}><Plus size={16} />Viết bài</button>}
        </div>
      </Section>

      <ErrorText>{error}</ErrorText>
      {loading && !data ? <Loading /> : !rows.length ? <Empty>Chưa có bài viết phù hợp.</Empty> : (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {rows.map((article) => (
            <Section key={article.id} className="flex flex-col gap-3 p-4">
              <div className="relative aspect-[16/10] overflow-hidden rounded-xl border border-zinc-800 bg-zinc-950">
                {article.coverImageUrl
                  ? <img src={article.coverImageUrl} alt="" className="h-full w-full object-cover" loading="lazy" />
                  : <div className="flex h-full items-center justify-center text-xs text-zinc-500">Chưa có ảnh bìa</div>}
                {article.featured && (
                  <span className="absolute left-2 top-2 inline-flex items-center gap-1 rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-zinc-950">
                    <Star size={11} />Nổi bật
                  </span>
                )}
              </div>
              <div className="space-y-1">
                <div className="flex flex-wrap gap-1.5">
                  <Badge tone="violet">{ARTICLE_CATEGORIES[article.category]?.short || article.category}</Badge>
                  <Badge map={CONTENT_STATUS} value={article.workflow.status} />
                  {article.workflow.phase && <Badge map={CONTENT_PHASE} value={article.workflow.phase} />}
                </div>
                <h3 className="font-semibold leading-snug text-zinc-100">{article.title}</h3>
                <p className="truncate text-xs text-zinc-500">/blog/{article.slug}</p>
                <p className="text-xs text-zinc-400">
                  Đăng {formatDateTime(article.startsAt)}{article.endsAt ? ` · ẩn ${formatDateTime(article.endsAt)}` : ""} · {article.readingMinutes} phút đọc
                </p>
                <p className="text-xs text-zinc-500">Soạn bởi {article.workflow.createdByName || "—"}</p>
                <InsightLine type="ARTICLE" item={article} />
              </div>
              <DecisionNote workflow={article.workflow} />
              <div className="mt-auto">
                <WorkflowActions api={contentApi.articles} item={article} label="bài viết" onChanged={reload}
                  onEdit={() => edit(article)}
                  extra={article.workflow.phase === "RUNNING" && (
                    <a className={btnGhost} href={`/blog/${article.slug}`} target="_blank" rel="noreferrer"><ExternalLink size={15} />Xem</a>
                  )} />
                {opening === article.id && <p className="mt-1 text-xs text-zinc-500">Đang mở bài…</p>}
              </div>
            </Section>
          ))}
        </div>
      )}
      <Pagination currentPage={page} totalPages={data?.page?.totalPages || 1} onPageChange={setPage} />

      {editing && (
        <Suspense fallback={<Loading text="Đang mở trình soạn…" />}>
          <ArticleFormDialog article={editing === "new" ? null : editing} defaultCategory={filters.category || undefined}
            onClose={() => setEditing(null)} onSaved={() => { setEditing(null); reload(); }} />
        </Suspense>
      )}
    </div>
  );
}
