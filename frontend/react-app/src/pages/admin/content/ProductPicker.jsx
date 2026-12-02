import { useEffect, useState } from "react";
import { Check, Search } from "lucide-react";
import AdminDialog, { AdminDialogBody, AdminDialogFooter, AdminDialogHeader } from "../../../components/admin/common/AdminDialog";
import { ErrorText, btnGhost, btnPrimary, control } from "../../../components/admin/recruitment/RecruitmentUi";
import { storefrontApi } from "../../../api/storefront/storefrontApi";

/** Rút gọn thẻ sản phẩm storefront → {id, name, imageUrl} để lưu trong form. */
const toRef = (p) => ({ id: p.id, name: p.name, imageUrl: p.imageUrl || null });

/**
 * Chọn sản phẩm đang bán (tìm theo tên). {@code multiple}: chọn nhiều cho "Mua theo bài viết";
 * ngược lại chọn một để nhúng vào nội dung.
 */
export default function ProductPicker({ title, multiple = false, selected = [], max = 12, onClose, onConfirm }) {
  const [keyword, setKeyword] = useState("");
  const [query, setQuery] = useState("");
  const [rows, setRows] = useState([]);
  const [error, setError] = useState("");
  const [picked, setPicked] = useState(selected);

  useEffect(() => {
    const timer = setTimeout(() => setQuery(keyword.trim()), 300);
    return () => clearTimeout(timer);
  }, [keyword]);

  useEffect(() => {
    const controller = new AbortController();
    const params = new URLSearchParams({ page: "0", size: "12" });
    if (query) {
      params.set("keyword", query);
      params.set("searchType", "PRODUCT");
    }
    storefrontApi.products(params, { signal: controller.signal })
      .then((page) => { setRows((page?.content || []).map(toRef)); setError(""); })
      .catch((e) => { if (!controller.signal.aborted) setError(e.message); });
    return () => controller.abort();
  }, [query]);

  const isPicked = (id) => picked.some((p) => p.id === id);
  const toggle = (product) => {
    if (!multiple) return onConfirm([product]);
    setPicked((current) => (isPicked(product.id)
      ? current.filter((p) => p.id !== product.id)
      : current.length >= max ? current : [...current, product]));
    return undefined;
  };

  return (
    <AdminDialog onClose={onClose} size="lg">
      <AdminDialogHeader title={title} description={multiple ? `Chọn tối đa ${max} sản phẩm, theo thứ tự bấm chọn.` : "Bấm vào sản phẩm để chèn vào bài."} onClose={onClose} />
      <AdminDialogBody className="space-y-3">
        <div className="relative">
          <Search size={15} className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-zinc-500" />
          <input className={`${control} pl-9`} value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="Tên sản phẩm…" autoFocus />
        </div>
        <ErrorText>{error}</ErrorText>
        <ul className="grid max-h-[24rem] gap-2 overflow-y-auto sm:grid-cols-2">
          {rows.map((product) => (
            <li key={product.id}>
              <button type="button" onClick={() => toggle(product)} aria-pressed={multiple ? isPicked(product.id) : undefined}
                className={`flex w-full items-center gap-3 rounded-xl border p-2 text-left ${isPicked(product.id) ? "border-amber-400 bg-amber-500/10" : "border-zinc-800 hover:border-zinc-600"}`}>
                <span className="h-12 w-12 shrink-0 overflow-hidden rounded-lg bg-zinc-800">
                  {product.imageUrl && <img src={product.imageUrl} alt="" className="h-full w-full object-cover" />}
                </span>
                <span className="min-w-0 flex-1 truncate text-sm text-zinc-200">{product.name}</span>
                {isPicked(product.id) && <Check size={16} className="text-amber-300" />}
              </button>
            </li>
          ))}
          {rows.length === 0 && !error && <li className="py-6 text-center text-sm text-zinc-500 sm:col-span-2">Không tìm thấy sản phẩm đang bán.</li>}
        </ul>
      </AdminDialogBody>
      {multiple && (
        <AdminDialogFooter>
          <span className="mr-auto text-xs text-zinc-400">Đã chọn {picked.length}/{max}</span>
          <button type="button" className={btnGhost} onClick={onClose}>Hủy</button>
          <button type="button" className={btnPrimary} onClick={() => onConfirm(picked)}>Xong</button>
        </AdminDialogFooter>
      )}
    </AdminDialog>
  );
}
