import { createContext, useContext } from "react";

export const SeasonContext = createContext(null);

/** Theme mùa đang áp dụng ({id, preset, accent, effect, ...}) hoặc null. */
export const useSeason = () => useContext(SeasonContext)?.season || null;

/** Thuộc tính gắn lên .customer-shell để CSS theme mùa có hiệu lực. */
export function useSeasonShellProps() {
  const season = useSeason();
  return season ? { "data-season": season.preset.toLowerCase() } : {};
}
