import { useEffect, useRef, useState } from "react";
import { EditorContent, Node, NodeViewWrapper, ReactNodeViewRenderer, useEditor, useEditorState } from "@tiptap/react";
import StarterKit from "@tiptap/starter-kit";
import Image from "@tiptap/extension-image";
import {
  Bold, Heading2, Heading3, ImagePlus, Italic, Link2, List, ListOrdered, Loader2, Minus, Quote, Redo2, ShoppingBag,
  Strikethrough, Trash2, Underline, Undo2,
} from "lucide-react";
import { contentApi } from "../../../api/admin/contentApi";
import { storefrontApi } from "../../../api/storefront/storefrontApi";
import { safeHref } from "../../../config/seasonalThemes";
import ProductPicker from "./ProductPicker";
import "../../../components/customer/Article/article.css";

/** Khung thẻ sản phẩm trong trình soạn: hiện tên + ảnh để người soạn biết đã chèn gì. */
function ProductEmbedView({ node, deleteNode, selected }) {
  const id = node.attrs.id;
  const [product, setProduct] = useState(null);
  useEffect(() => {
    const controller = new AbortController();
    storefrontApi.detail(id, { signal: controller.signal }).then(setProduct).catch(() => setProduct(false));
    return () => controller.abort();
  }, [id]);
  return (
    <NodeViewWrapper className={`my-4 flex items-center gap-3 rounded-xl border p-3 ${selected ? "border-amber-400" : "border-zinc-700"} bg-zinc-900`} data-drag-handle="">
      <span className="h-14 w-14 shrink-0 overflow-hidden rounded-lg bg-zinc-800">
        {product?.imageUrl && <img src={product.imageUrl} alt="" className="h-full w-full object-cover" />}
      </span>
      <span className="min-w-0 flex-1 text-sm">
        <span className="block text-xs uppercase tracking-wider text-amber-300">Thẻ sản phẩm</span>
        <span className="block truncate text-zinc-100">{product === false ? "Sản phẩm không còn bán — thẻ sẽ bị ẩn" : product?.name || "Đang tải…"}</span>
      </span>
      <button type="button" onClick={deleteNode} className="rounded-lg p-2 text-zinc-400 hover:bg-zinc-800 hover:text-rose-300" aria-label="Gỡ thẻ sản phẩm">
        <Trash2 size={15} />
      </button>
    </NodeViewWrapper>
  );
}

/** Node TipTap cho thẻ sản phẩm nhúng: lưu thành <div data-product-card="uuid"></div> (backend cho phép đúng dạng này). */
const ProductEmbed = Node.create({
  name: "productCard",
  group: "block",
  atom: true,
  draggable: true,
  addAttributes() {
    return {
      id: {
        default: null,
        parseHTML: (element) => element.getAttribute("data-product-card"),
        renderHTML: (attributes) => ({ "data-product-card": attributes.id }),
      },
    };
  },
  parseHTML() {
    return [{ tag: "div[data-product-card]" }];
  },
  renderHTML({ HTMLAttributes }) {
    return ["div", HTMLAttributes];
  },
  addNodeView() {
    return ReactNodeViewRenderer(ProductEmbedView);
  },
});

function ToolButton({ label, active, disabled, onClick, children }) {
  return (
    <button type="button" title={label} aria-label={label} aria-pressed={active} disabled={disabled}
      onMouseDown={(e) => e.preventDefault()} onClick={onClick}
      className={`grid h-8 w-8 place-items-center rounded-lg text-zinc-300 hover:bg-zinc-800 disabled:opacity-40 ${active ? "bg-amber-500/15 text-amber-200" : ""}`}>
      {children}
    </button>
  );
}

/** Trình soạn bài viết (TipTap). {@code value} chỉ đọc lúc khởi tạo; mỗi thay đổi gọi onChange(html). */
export default function RichTextEditor({ value, onChange, onError }) {
  const fileInput = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [picking, setPicking] = useState(false);
  const editor = useEditor({
    extensions: [
      StarterKit.configure({
        heading: { levels: [2, 3, 4] },
        link: { openOnClick: false, autolink: true, defaultProtocol: "https" },
      }),
      Image.configure({ inline: false }),
      ProductEmbed,
    ],
    content: value || "",
    immediatelyRender: true,
    editorProps: { attributes: { class: "article-body min-h-[22rem] px-5 py-4 focus:outline-none", "aria-label": "Nội dung bài viết" } },
    onUpdate: ({ editor: e }) => onChange(e.isEmpty ? "" : e.getHTML()),
  });

  const state = useEditorState({
    editor,
    selector: ({ editor: e }) => (e ? {
      bold: e.isActive("bold"), italic: e.isActive("italic"), underline: e.isActive("underline"), strike: e.isActive("strike"),
      h2: e.isActive("heading", { level: 2 }), h3: e.isActive("heading", { level: 3 }),
      bullet: e.isActive("bulletList"), ordered: e.isActive("orderedList"), quote: e.isActive("blockquote"),
      link: e.isActive("link"), canUndo: e.can().undo(), canRedo: e.can().redo(),
    } : {}),
  });

  if (!editor) return null;
  const chain = () => editor.chain().focus();

  const setLink = () => {
    const current = editor.getAttributes("link").href || "";
    const input = window.prompt("Đường dẫn (bắt đầu bằng / cho trang trong cửa hàng, hoặc https://). Để trống để bỏ link.", current);
    if (input === null) return;
    if (!input.trim()) return chain().extendMarkRange("link").unsetLink().run();
    const target = safeHref(input.trim());
    if (!target) return onError?.("Link chỉ nhận đường dẫn bắt đầu bằng / hoặc https://");
    return chain().extendMarkRange("link").setLink({ href: target.href }).run();
  };

  const uploadImage = async (event) => {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;
    if (!["image/jpeg", "image/png", "image/webp"].includes(file.type)) return onError?.("Chỉ nhận ảnh JPG, PNG hoặc WebP");
    if (file.size > 5 * 1024 * 1024) return onError?.("Ảnh tối đa 5 MB");
    setUploading(true);
    try {
      const image = await contentApi.uploadImage("ARTICLE", file);
      chain().setImage({ src: image.url, alt: file.name.replace(/\.[^.]+$/, "") }).run();
    } catch (e) {
      onError?.(e.message);
    } finally {
      setUploading(false);
    }
  };

  return (
    <div className="overflow-hidden rounded-xl border border-zinc-700 bg-zinc-950">
      <div className="sticky top-0 z-10 flex flex-wrap items-center gap-0.5 border-b border-zinc-800 bg-zinc-900 px-2 py-1.5" role="toolbar" aria-label="Định dạng">
        <ToolButton label="Tiêu đề lớn" active={state.h2} onClick={() => chain().toggleHeading({ level: 2 }).run()}><Heading2 size={16} /></ToolButton>
        <ToolButton label="Tiêu đề nhỏ" active={state.h3} onClick={() => chain().toggleHeading({ level: 3 }).run()}><Heading3 size={16} /></ToolButton>
        <span className="mx-1 h-5 w-px bg-zinc-700" />
        <ToolButton label="In đậm" active={state.bold} onClick={() => chain().toggleBold().run()}><Bold size={16} /></ToolButton>
        <ToolButton label="In nghiêng" active={state.italic} onClick={() => chain().toggleItalic().run()}><Italic size={16} /></ToolButton>
        <ToolButton label="Gạch chân" active={state.underline} onClick={() => chain().toggleUnderline().run()}><Underline size={16} /></ToolButton>
        <ToolButton label="Gạch ngang" active={state.strike} onClick={() => chain().toggleStrike().run()}><Strikethrough size={16} /></ToolButton>
        <span className="mx-1 h-5 w-px bg-zinc-700" />
        <ToolButton label="Danh sách" active={state.bullet} onClick={() => chain().toggleBulletList().run()}><List size={16} /></ToolButton>
        <ToolButton label="Danh sách đánh số" active={state.ordered} onClick={() => chain().toggleOrderedList().run()}><ListOrdered size={16} /></ToolButton>
        <ToolButton label="Trích dẫn" active={state.quote} onClick={() => chain().toggleBlockquote().run()}><Quote size={16} /></ToolButton>
        <ToolButton label="Đường kẻ" onClick={() => chain().setHorizontalRule().run()}><Minus size={16} /></ToolButton>
        <span className="mx-1 h-5 w-px bg-zinc-700" />
        <ToolButton label="Chèn link" active={state.link} onClick={setLink}><Link2 size={16} /></ToolButton>
        <ToolButton label="Chèn ảnh" disabled={uploading} onClick={() => fileInput.current?.click()}>
          {uploading ? <Loader2 size={16} className="animate-spin" /> : <ImagePlus size={16} />}
        </ToolButton>
        <ToolButton label="Chèn thẻ sản phẩm" onClick={() => setPicking(true)}><ShoppingBag size={16} /></ToolButton>
        <span className="ml-auto flex gap-0.5">
          <ToolButton label="Hoàn tác" disabled={!state.canUndo} onClick={() => chain().undo().run()}><Undo2 size={16} /></ToolButton>
          <ToolButton label="Làm lại" disabled={!state.canRedo} onClick={() => chain().redo().run()}><Redo2 size={16} /></ToolButton>
        </span>
      </div>
      <EditorContent editor={editor} />
      <input ref={fileInput} type="file" accept="image/jpeg,image/png,image/webp" className="hidden" onChange={uploadImage} />
      {picking && (
        <ProductPicker title="Chèn thẻ sản phẩm vào bài" onClose={() => setPicking(false)}
          onConfirm={([product]) => {
            setPicking(false);
            if (!product) return;
            // Thẻ sản phẩm luôn nằm ở cấp cao nhất của bài (không lọt vào danh sách / trích dẫn): chèn sau khối đang chứa con trỏ.
            const { $from } = editor.state.selection;
            const at = $from.depth > 0 ? $from.after(1) : editor.state.doc.content.size;
            chain().insertContentAt(at, { type: "productCard", attrs: { id: product.id } }).run();
          }} />
      )}
    </div>
  );
}
