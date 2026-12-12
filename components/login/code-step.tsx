"use client";

import { Block } from "baseui/block";
import { Button } from "baseui/button";
import { ButtonDock } from "baseui/button-dock";
import { PinCode } from "baseui/pin-code";
import { HeadingMedium, ParagraphMedium } from "baseui/typography";
import { useEffect, useState } from "react";

const EMPTY_CODE = ["", "", "", ""];
const RESEND_SECONDS = 180;

type Props = {
  phone: string;
  /** When the last code was requested, in milliseconds. */
  sentAt: number;
  onResend: () => void;
};

export function CodeStep({ phone, sentAt, onResend }: Props) {
  const [code, setCode] = useState(EMPTY_CODE);
  const [now, setNow] = useState(sentAt);

  useEffect(() => {
    const timer = setInterval(() => setNow(Date.now()), 250);
    return () => clearInterval(timer);
  }, []);

  const left = Math.max(0, RESEND_SECONDS - Math.max(0, Math.floor((now - sentAt) / 1000)));
  const countdown = `${Math.floor(left / 60)}:${String(left % 60).padStart(2, "0")}`;

  return (
    <>
      <Block flex="1" padding="0 16px">
        <HeadingMedium as="h1" margin={0}>
          Введите код
        </HeadingMedium>
        <ParagraphMedium margin="4px 0 24px">
          Отправили код в WhatsApp на
          <br />
          +7 {phone}
        </ParagraphMedium>
        <PinCode
          aria-label="Код"
          autoComplete="one-time-code"
          autoFocus
          size="large"
          values={code}
          onChange={({ values }) => setCode(values)}
        />
      </Block>
      <ButtonDock
        secondaryActions={[
          <Button
            key="whatsapp"
            kind="secondary"
            size="large"
            href="https://wa.me/"
            target="_blank"
            rel="noopener noreferrer"
          >
            Открыть WhatsApp
          </Button>,
        ]}
        primaryAction={
          <Button
            kind="secondary"
            size="large"
            disabled={left > 0}
            onClick={() => {
              setCode(EMPTY_CODE);
              onResend();
            }}
          >
            {left > 0 ? `Отправить ещё раз ${countdown}` : "Отправить ещё раз"}
          </Button>
        }
      />
    </>
  );
}
