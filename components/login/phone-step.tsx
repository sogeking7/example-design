"use client";

import { Block } from "baseui/block";
import { Button } from "baseui/button";
import { ButtonDock } from "baseui/button-dock";
import {
  DEFAULT_MAX_DROPDOWN_HEIGHT,
  DEFAULT_MAX_DROPDOWN_WIDTH,
  PhoneInputLite,
  SIZE,
  type Country,
} from "baseui/phone-input";
import { HeadingMedium, ParagraphMedium } from "baseui/typography";

const KAZAKHSTAN: Country = { id: "KZ", label: "Казахстан", dialCode: "+7" };
const PHONE_LENGTH = 10;

type Props = {
  phone: string;
  onChange: (phone: string) => void;
  onSubmit: () => void;
};

export function PhoneStep({ phone, onChange, onSubmit }: Props) {
  const complete = phone.replace(/\D/g, "").length === PHONE_LENGTH;

  return (
    <Block
      as="form"
      display="flex"
      flexDirection="column"
      flex="1"
      onSubmit={(e: React.FormEvent) => {
        e.preventDefault();
        if (complete) onSubmit();
      }}
    >
      <Block flex="1" padding="0 16px">
        <HeadingMedium as="h1" margin={0}>
          Введите номер телефона
        </HeadingMedium>
        <ParagraphMedium margin="4px 0 24px">Пришлём код для подтверждения</ParagraphMedium>
        <PhoneInputLite
          aria-label="Номер телефона"
          countries={{ KZ: KAZAKHSTAN }}
          country={KAZAKHSTAN}
          text={phone}
          onTextChange={(e) => onChange(e.currentTarget.value)}
          size={SIZE.large}
          clearable
          // Base's own defaults. It sets them with defaultProps, which React 19 ignores here.
          overrides={{}}
          maxDropdownHeight={DEFAULT_MAX_DROPDOWN_HEIGHT}
          maxDropdownWidth={DEFAULT_MAX_DROPDOWN_WIDTH}
        />
      </Block>
      <ButtonDock
        primaryAction={
          <Button type="submit" size="large" disabled={!complete}>
            Далее
          </Button>
        }
      />
    </Block>
  );
}
