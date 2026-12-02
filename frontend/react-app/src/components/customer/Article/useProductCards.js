import { useEffect, useState } from "react";
import { storefrontApi } from "../../../api/storefront/storefrontApi";
import { orderCards } from "../../../pages/customer/wishlistLogic";

/** Lấy thẻ sản phẩm (đang bán) theo danh sách id, giữ thứ tự; sản phẩm ngừng bán bị bỏ. */
export function useProductCards(ids) {
  const key = ids.join(",");
  // Kết quả gắn với key đã tải, nên đổi danh sách id thì thẻ cũ không còn hiện.
  const [state, setState] = useState({ key: "", cards: [] });
  useEffect(() => {
    if (!key) return undefined;
    const list = key.split(",");
    const controller = new AbortController();
    const query = new URLSearchParams({ page: "0", size: String(list.length) });
    list.forEach((id) => query.append("ids", id));
    storefrontApi.products(query, { signal: controller.signal })
      .then((page) => setState({ key, cards: orderCards(page?.content || [], list) }))
      .catch(() => {});
    return () => controller.abort();
  }, [key]);
  return key && state.key === key ? state.cards : [];
}
