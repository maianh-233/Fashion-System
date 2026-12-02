import { useEffect, useRef, useState } from "react";

/** [ref, inView]: phần tử có ít nhất {@code threshold} diện tích nằm trong khung nhìn hay không. */
export function useInView(threshold = 0.5) {
  const ref = useRef(null);
  const [inView, setInView] = useState(false);
  useEffect(() => {
    const node = ref.current;
    if (!node || typeof IntersectionObserver === "undefined") return undefined;
    const observer = new IntersectionObserver(([entry]) => setInView(entry.isIntersecting), { threshold });
    observer.observe(node);
    return () => observer.disconnect();
  }, [threshold]);
  return [ref, inView];
}
