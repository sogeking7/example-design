"use client";

import { Block } from "baseui/block";
import ArrowLeft from "baseui/icon/arrow-left";
import { MobileHeader } from "baseui/mobile-header";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { CodeStep } from "./code-step";
import { PhoneStep } from "./phone-step";

export function Login() {
  const router = useRouter();
  const [phone, setPhone] = useState("");
  // Null while the number is being entered. No code is really sent: there is no server yet.
  const [sentAt, setSentAt] = useState<number | null>(null);

  return (
    <Block
      as="main"
      display="flex"
      flexDirection="column"
      height="100dvh"
      maxWidth="390px"
      margin="0 auto"
    >
      <MobileHeader
        navButton={{
          label: "Назад",
          renderIcon: ArrowLeft,
          onClick: () => (sentAt === null ? router.back() : setSentAt(null)),
        }}
      />
      {sentAt === null ? (
        <PhoneStep phone={phone} onChange={setPhone} onSubmit={() => setSentAt(Date.now())} />
      ) : (
        <CodeStep phone={phone} sentAt={sentAt} onResend={() => setSentAt(Date.now())} />
      )}
    </Block>
  );
}
