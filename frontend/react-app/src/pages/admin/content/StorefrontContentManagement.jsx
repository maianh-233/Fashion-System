import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { ChartColumn, ExternalLink, Image as ImageIcon, Newspaper, Palette, Plus, Search } from "lucide-react";
import PageGuide from "../../../components/admin/common/PageGuide";
import AdminCatalogPageHeader from "../../../components/admin/common/AdminCatalogPageHeader";
import Pagination from "../../../components/common/Pagination";
import {
  Badge, Empty, ErrorText, Field, Loading, Section, btnGhost, btnPrimary, control, useLoader,
} from "../../../components/admin/recruitment/RecruitmentUi";
import { contentApi } from "../../../api/admin/contentApi";
import { SEASON_EFFECTS, SEASON_PRESETS } from "../../../config/seasonalThemes";
import ArticleList from "./ArticleList";
import ContentPerformance from "./ContentPerformance";
import BannerFormDialog from "./BannerFormDialog";
import ThemeFormDialog, { ThemeSwatch } from "./ThemeFormDialog";
import { DecisionNote, InsightLine, WorkflowActions } from "./ContentParts";
import { CONTENT_PHASE, CONTENT_STATUS, PLACEMENTS, formatWindow, themePreviewData } from "./contentLogic";
import { openThemePreview } from "./themePreview";

const TABS = [["banners", "Banner", ImageIcon], ["themes", "Giao diện mùa lễ hội", Palette], ["articles", "Bài viết", Newspaper],
  ["performance", "Hiệu quả", ChartColumn]];

/** Nội dung trang khách hàng: banner theo vị trí, giao diện theo mùa lễ hội và bài viết, có quy trình duyệt. */
export default function StorefrontContentManagement() {
  const [params, setParams] = useSearchParams();
  const lookups = useLoader((signal) => contentApi.lookups({ signal }), []);
  const can = lookups.data;
  const tab = TABS.some(([key]) => key === params.get("tab")) ? params.get("tab") : "banners";

  return (
    <div className="admin-catalog-page space-y-5 text-zinc-100 [&>*]:min-w-0">
      <AdminCatalogPageHeader icon={Palette} eyebrow="Marketing" title="Nội dung trang khách"
        description="Đổi banner theo chiến dịch, khoác áo mới cho trang khách dịp lễ Tết, đăng tin tức thời trang và mẹo phối đồ. Nội dung chỉ hiện sau khi được duyệt."
        status={can ? (can.canPublish ? "Soạn và duyệt" : can.canManage ? "Soạn, cần Admin duyệt" : "Chỉ xem") : ""} />
      <PageGuide id="storefrontContent" />
      <ErrorText>{lookups.error}</ErrorText>
      <div className="flex flex-wrap gap-2" role="tablist">
        {TABS.map(([key, label, Icon]) => (
          <button key={key} type="button" role="tab" aria-selected={tab === key}
            onClick={() => setParams(key === "banners" ? {} : { tab: key }, { replace: true })}
            className={`inline-flex items-center gap-2 rounded-xl border px-3 py-2 text-sm ${tab === key ? "border-amber-400 bg-amber-500/10 text-amber-200" : "border-zinc-700 text-zinc-400 hover:text-zinc-200"}`}>
            <Icon size={16} />{label}
          </button>
        ))}
      </div>
      {tab === "themes" ? <ThemeList can={can} />
        : tab === "articles" ? <ArticleList can={can} />
          : tab === "performance" ? <ContentPerformance />
            : <BannerList can={can} />}
    </div>
  );
}

/** Bộ lọc chung: tìm kiếm (debounce), trạng thái, giai đoạn. */
function useFilters(initial = {}) {
  const [filters, setFilters] = useState({ status: "", phase: "", ...initial });
  const [draft, setDraft] = useState("");
  const [keyword, setKeyword] = useState("");
  const [page, setPage] = useState(1);
  useEffect(() => {
    const timer = setTimeout(() => { setKeyword(draft.trim()); setPage(1); }, 300);
    return () => clearTimeout(timer);
  }, [draft]);
  const setFilter = (key) => (event) => { setFilters((f) => ({ ...f, [key]: event.target.value })); setPage(1); };
  return { filters, setFilter, draft, setDraft, keyword, page, setPage };
}

function StatusFilters({ f, placeholder, children, action }) {
  return (
    <Section>
      <div className="flex flex-wrap items-end gap-3">
        <Field label="Tìm kiếm" className="min-w-[14rem] flex-1">
          <div className="relative">
            <Search size={15} className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
            <input className={`${control} pl-9`} value={f.draft} onChange={(e) => f.setDraft(e.target.value)} placeholder={placeholder} />
          </div>
        </Field>
        {children}
        <Field label="Trạng thái" className="min-w-[9rem] flex-1 sm:flex-none">
          <select className={control} value={f.filters.status} onChange={f.setFilter("status")}>
            <option value="">Tất cả</option>
            {Object.entries(CONTENT_STATUS).map(([value, s]) => <option key={value} value={value}>{s.label}</option>)}
          </select>
        </Field>
        <Field label="Giai đoạn" className="min-w-[9rem] flex-1 sm:flex-none">
          <select className={control} value={f.filters.phase} onChange={f.setFilter("phase")}>
            <option value="">Tất cả</option>
            {Object.entries(CONTENT_PHASE).map(([value, p]) => <option key={value} value={value}>{p.label}</option>)}
          </select>
        </Field>
        {action}
      </div>
    </Section>
  );
}

function StatusBadges({ workflow }) {
  return (
    <div className="flex flex-wrap gap-1.5">
      <Badge map={CONTENT_STATUS} value={workflow.status} />
      {workflow.phase && <Badge map={CONTENT_PHASE} value={workflow.phase} />}
    </div>
  );
}

const totalPages = (data) => data?.page?.totalPages || data?.totalPages || 1;

// ------------------------------------------------------------------ banner

function BannerList({ can }) {
  const f = useFilters({ placement: "" });
  const [editing, setEditing] = useState(null);
  const { data, error, loading, reload } = useLoader(
    (signal) => contentApi.banners.list({ ...f.filters, q: f.keyword, page: f.page - 1, size: 12 }, { signal }),
    [f.filters, f.keyword, f.page]);
  const rows = data?.content || [];

  return (
    <div className="space-y-5 [&>*]:min-w-0">
      <StatusFilters f={f} placeholder="Tiêu đề banner…"
        action={can?.canManage && <button type="button" className={`${btnPrimary} ml-auto`} onClick={() => setEditing("new")}><Plus size={16} />Tạo banner</button>}>
        <Field label="Vị trí" className="min-w-[12rem] flex-1 sm:flex-none">
          <select className={control} value={f.filters.placement} onChange={f.setFilter("placement")}>
            <option value="">Tất cả</option>
            {Object.entries(PLACEMENTS).map(([value, p]) => <option key={value} value={value}>{p.label}</option>)}
          </select>
        </Field>
      </StatusFilters>

      <ErrorText>{error}</ErrorText>
      {loading && !data ? <Loading /> : !rows.length ? <Empty>Chưa có banner phù hợp. Khi không có banner chính nào đang hiển thị, trang chủ dùng banner tự sinh từ bộ sưu tập mới nhất.</Empty> : (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {rows.map((banner) => (
            <Section key={banner.id} className="flex flex-col gap-3 p-4">
              <div className="aspect-[12/5] overflow-hidden rounded-xl border border-zinc-800 bg-zinc-950">
                {banner.imageUrl
                  ? <img src={banner.imageUrl} alt="" className="h-full w-full object-cover" loading="lazy" />
                  : <div className="flex h-full items-center justify-center text-xs text-zinc-500">Chưa có ảnh</div>}
              </div>
              <div className="space-y-1">
                <StatusBadges workflow={banner.workflow} />
                <h3 className="font-semibold text-zinc-100">{banner.title}</h3>
                <p className="text-xs text-zinc-400">{PLACEMENTS[banner.placement]?.label} · thứ tự {banner.sortOrder}</p>
                <p className="text-xs text-zinc-500">{formatWindow(banner.startsAt, banner.endsAt)}</p>
                <p className="text-xs text-zinc-500">Soạn bởi {banner.workflow.createdByName || "—"}</p>
                <InsightLine type="BANNER" item={banner} />
              </div>
              <DecisionNote workflow={banner.workflow} />
              <div className="mt-auto">
                <WorkflowActions api={contentApi.banners} item={banner} label="banner" onChanged={reload}
                  onEdit={() => setEditing(banner)} />
              </div>
            </Section>
          ))}
        </div>
      )}
      <Pagination currentPage={f.page} totalPages={totalPages(data)} onPageChange={f.setPage} />

      {editing && (
        <BannerFormDialog banner={editing === "new" ? null : editing} defaultPlacement={f.filters.placement || undefined}
          onClose={() => setEditing(null)} onSaved={() => { setEditing(null); reload(); }} />
      )}
    </div>
  );
}

// ------------------------------------------------------------------ giao diện mùa lễ hội

function ThemeList({ can }) {
  const f = useFilters();
  const [editing, setEditing] = useState(null);
  const { data, error, loading, reload } = useLoader(
    (signal) => contentApi.themes.list({ ...f.filters, q: f.keyword, page: f.page - 1, size: 12 }, { signal }),
    [f.filters, f.keyword, f.page]);
  const rows = data?.content || [];

  return (
    <div className="space-y-5 [&>*]:min-w-0">
      <StatusFilters f={f} placeholder="Tên giao diện…"
        action={can?.canManage && <button type="button" className={`${btnPrimary} ml-auto`} onClick={() => setEditing("new")}><Plus size={16} />Tạo giao diện</button>} />

      <ErrorText>{error}</ErrorText>
      {loading && !data ? <Loading /> : !rows.length ? <Empty>Chưa có giao diện mùa lễ hội. Trang khách đang dùng giao diện mặc định.</Empty> : (
        <div className="grid gap-4 lg:grid-cols-2">
          {rows.map((theme) => {
            const preset = SEASON_PRESETS[theme.preset];
            return (
              <Section key={theme.id} className="flex flex-col gap-3 p-4">
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div className="space-y-1">
                    <StatusBadges workflow={theme.workflow} />
                    <h3 className="font-semibold text-zinc-100">{theme.name}</h3>
                    <p className="text-xs text-zinc-400">
                      Mẫu {preset?.label || theme.preset} · {SEASON_EFFECTS[theme.effect]?.label || theme.effect}
                      {theme.accentColor ? ` · màu ${theme.accentColor}` : ""}
                    </p>
                    <p className="text-xs text-zinc-500">{formatWindow(theme.startsAt, theme.endsAt)}</p>
                    <InsightLine type="THEME" item={theme} />
                  </div>
                </div>
                <ThemeSwatch accent={theme.accentColor || preset?.accent} announcement={theme.announcementText} decorImageUrl={theme.decorImageUrl} />
                <DecisionNote workflow={theme.workflow} />
                <div className="mt-auto">
                  <WorkflowActions api={contentApi.themes} item={theme} label="giao diện" onChanged={reload}
                    onEdit={() => setEditing(theme)}
                    extra={(
                      <button type="button" className={btnGhost} onClick={() => openThemePreview(themePreviewData(theme))}>
                        <ExternalLink size={15} />Xem trước
                      </button>
                    )} />
                </div>
              </Section>
            );
          })}
        </div>
      )}
      <Pagination currentPage={f.page} totalPages={totalPages(data)} onPageChange={f.setPage} />

      {editing && (
        <ThemeFormDialog theme={editing === "new" ? null : editing}
          onClose={() => setEditing(null)} onSaved={() => { setEditing(null); reload(); }} />
      )}
    </div>
  );
}
