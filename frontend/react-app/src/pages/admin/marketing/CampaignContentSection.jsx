import { Section, useLoader } from "../../../components/admin/recruitment/RecruitmentUi";
import { contentApi } from "../../../api/admin/contentApi";
import { PerformanceTable } from "../content/ContentPerformance";
import { formatCount, formatCtr } from "../content/contentLogic";

/**
 * Banner, giao diện mùa và bài viết gắn với chiến dịch, kèm tổng lượt xem / click. Không có nội dung gắn kèm hoặc
 * người xem không có quyền đọc thì không hiện mục.
 */
export default function CampaignContentSection({ campaignId }) {
  const { data } = useLoader((signal) => contentApi.byCampaign(campaignId, { signal }), [campaignId]);
  const rows = data || [];
  if (rows.length === 0) return null;
  const views = rows.reduce((sum, r) => sum + r.views, 0);
  const clicks = rows.reduce((sum, r) => sum + r.clicks, 0);
  return (
    <Section title={`Nội dung trang khách (${rows.length})`}
      action={<span className="text-xs text-zinc-400">{formatCount(views)} lượt xem · {formatCount(clicks)} click · CTR {formatCtr(clicks, views)}</span>}>
      <PerformanceTable rows={rows} showCampaign={false} />
    </Section>
  );
}
