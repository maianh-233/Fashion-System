import { useEffect } from "react";

/** Đặt tiêu đề tab và meta description cho trang (SEO bài viết); trả lại giá trị cũ khi rời trang. */
export function usePageMeta(title, description) {
  useEffect(() => {
    if (!title) return undefined;
    const previousTitle = document.title;
    let meta = document.querySelector('meta[name="description"]');
    const created = !meta;
    if (created) {
      meta = document.createElement("meta");
      meta.setAttribute("name", "description");
      document.head.appendChild(meta);
    }
    const previousDescription = meta.getAttribute("content");
    document.title = title;
    if (description) meta.setAttribute("content", description);
    return () => {
      document.title = previousTitle;
      if (created) meta.remove();
      else if (previousDescription !== null) meta.setAttribute("content", previousDescription);
    };
  }, [title, description]);
}
