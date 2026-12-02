import { useState } from "react";
import { Link } from "react-router-dom";
import {
  Badge, Empty, ErrorText, Field, Loading, Section, Stat, control, useLoader,
} from "../../../components/admin/recruitment/RecruitmentUi";
import { contentApi } from "../../../api/admin/contentApi";
import { CONTENT_PHASE, CONTENT_STATUS, CONTENT_TYPES, formatCount, formatCtr, lastDays } from "./contentLogic";

const RANGES = [[7, "7 ngày qua"], [30, "30 ngày qua"], [90, "90 ngày qua"]];
const TAB_OF = { BANNER: "banners", THEME: "themes", ARTICLE: "articles" };

/** Bảng hiệu quả nội dung: lượt xem, click, CTR theo khoảng ngày; dùng ở tab Hiệu quả và trang chiến dịch. */
export function PerformanceTable({ rows, showCampaign = true }) {
  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[760px] text-sm">
        <thead className="text-left text-xs text-zinc-400">
          <tr className="border-b border-zinc-800">
            <th className="px-4 py-3 font-medium">Nội dung</th>
            <th className="px-4 py-3 font-medium">Trạng thái</th>
            {showCampaign && <th className="px-4 py-3 font-medium">Chiến dịch</th>}
            <th className="px-4 py-3 text-right font-medium">Lượt xem</th>
            <th className="px-4 py-3 text-right font-medium">Click</th>
            <th className="px-4 py-3 text-right font-medium">CTR</th>
          </tr>
        </thead>
        <tbody>
          {rows.map((row) => (
            <tr key={`${row.type}-${row.id}`} className="border-b border-zinc-800/70">
              <td className="px-4 py-3">
                <Badge tone="violet">{CONTENT_TYPES[row.type]?.label || row.type}</Badge>
                <Link to={`/admin/content?tab=${TAB_OF[row.type]}`} className="ml-2 font-medium text-zinc-100 hover:text-amber-300">{row.title}</Link>
                <p className="mt-0.5 text-xs text-zinc-500">{CONTENT_TYPES[row.type]?.views} · {CONTENT_TYPES[row.type]?.clicks}</p>
              </td>
              <td className="px-4 py-3">
                <div className="flex flex-wrap gap-1.5">
                  <Badge map={CONTENT_STATUS} value={row.status} />
                  {row.phase && <Badge map={CONTENT_PHASE} value={row.phase} />}
                </div>
              </td>
              {showCampaign && (
                <td className="px-4 py-3 text-xs text-zinc-300">
                  {row.campaign
                    ? <Link to={`/admin/marketing/campaigns/${row.campaign.id}`} className="hover:text-amber-300">{row.campaign.code} · {row.campaign.name}</Link>
                    : <span className="text-zinc-500">—</span>}
                </td>
              )}
              <td className="px-4 py-3 text-right tabular-nums text-zinc-200">{formatCount(row.views)}</td>
              <td className="px-4 py-3 text-right tabular-nums text-zinc-200">{formatCount(row.clicks)}</td>
              <td className="px-4 py-3 text-right tabular-nums text-zinc-300">{formatCtr(row.clicks, row.views)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

/** Tab Hiệu quả: tổng quan và xếp hạng nội dung theo click trong khoảng ngày. */
export default function ContentPerformance() {
  const [days, setDays] = useState(30);
  const [type, setType] = useState("");
  const range = lastDays(days);
  const { data, error, loading } = useLoader((signal) => contentApi.performance({ ...range, type }, { signal }), [range.from, range.to, type]);
  const rows = data?.rows || [];

  return (
    <div className="space-y-5 [&>*]:min-w-0">
      <Section>
        <div className="flex flex-wrap items-end gap-3">
          <Field label="Khoảng thời gian" className="min-w-[10rem]">
            <select className={control} value={days} onChange={(e) => setDays(Number(e.target.value))}>
              {RANGES.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
            </select>
          </Field>
          <Field label="Loại nội dung" className="min-w-[10rem]">
            <select className={control} value={type} onChange={(e) => setType(e.target.value)}>
              <option value="">Tất cả</option>
              {Object.entries(CONTENT_TYPES).map(([value, t]) => <option key={value} value={value}>{t.label}</option>)}
            </select>
          </Field>
          <p className="ml-auto max-w-md text-xs text-zinc-500">
            Lượt xem đếm một lần mỗi phiên trình duyệt cho mỗi nội dung; không tính lượt xem trước của admin. Đây là số ước lượng, không phải số khách duy nhất.
          </p>
        </div>
      </Section>
      <ErrorText>{error}</ErrorText>
      {data && (
        <div className="grid gap-3 sm:grid-cols-3">
          <Stat label="Lượt xem" value={formatCount(data.views)} />
          <Stat label="Click" value={formatCount(data.clicks)} />
          <Stat label="Tỉ lệ click (CTR)" value={formatCtr(data.clicks, data.views)} />
        </div>
      )}
      {loading && !data ? <Loading /> : !rows.length ? <Empty>Chưa có lượt xem hay click nào trong khoảng thời gian này.</Empty> : (
        <Section className="p-0"><PerformanceTable rows={rows} /></Section>
      )}
    </div>
  );
}
