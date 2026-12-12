"use client";

import { BaseProvider, LightTheme } from "baseui";
import { useServerInsertedHTML } from "next/navigation";
import { useRef, useState } from "react";
import { Client, Server } from "styletron-engine-monolithic";
import { Provider as StyletronProvider } from "styletron-react";

const HYDRATE_ATTR = "data-hydrate";

function createEngine() {
  if (typeof window === "undefined") return new Server();

  // Tell the client engine which rules the server already sent. Streaming can
  // produce several style tags, and the engine's `hydrate` option accepts only one.
  const client = new Client();
  document.querySelectorAll(`style[${HYDRATE_ATTR}]`).forEach((tag) => {
    for (const key of tag.getAttribute(HYDRATE_ATTR)!.split(" ")) {
      client.cache[key] = true;
    }
  });
  return client;
}

/** Sets up Base Web with its default theme and server-rendered styles. */
export function Providers({ children }: { children: React.ReactNode }) {
  const [engine] = useState(createEngine);
  const sentRules = useRef(new Set<string>());

  useServerInsertedHTML(() => {
    if (!(engine instanceof Server)) return null;
    const fresh = Object.entries(engine.cache).filter(([key]) => !sentRules.current.has(key));
    if (fresh.length === 0) return null;
    fresh.forEach(([key]) => sentRules.current.add(key));
    return (
      <style
        {...{ [HYDRATE_ATTR]: fresh.map(([key]) => key).join(" ") }}
        dangerouslySetInnerHTML={{ __html: fresh.map(([, css]) => css).join("") }}
      />
    );
  });

  return (
    <StyletronProvider value={engine}>
      <BaseProvider theme={LightTheme}>{children}</BaseProvider>
    </StyletronProvider>
  );
}
