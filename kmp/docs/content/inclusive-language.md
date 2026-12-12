# Inclusive language

Words, forms and pictures that include everyone: words to use and to avoid, and rules for names, surveys, links and images.

Source: https://base.uber.com/6d2425e9f/p/0461e9

Applies to every string, also to names in code that people may see (error texts, logs, API names).

## Rules for the interface

### Actions and links

- MUST name where the action leads: "Browse classes", "Go to invoices". MUST NOT use "Click here", "See details" or "Learn more".
- MUST use "open", "choose", "access". MUST NOT use "click" or "tap here". Not everyone uses a finger or a mouse.
- MUST NOT use direction words. "Select from these options", not "Select from the options below".
- MUST write "turned off" or "deactivated", and "turned on" or "activated". MUST NOT write "disabled" or "enabled" for an account or
  setting.

### Forms

- MUST show the label and the instructions before the field, so that people who listen get them before they type. "Use at least 8
  characters" comes first. The `hint` of `TextField` is read together with the label, but on the screen it stands after the field. Use it for
  short additions and errors.
- MUST NOT use the placeholder instead of a label or a hint. It vanishes while typing.
- Names:
  - MUST accept long names, one-part names, symbols and special characters. MUST NOT require a middle name or both a first and a
    last name.
  - MUST let people change their name. If the law needs the legal name, also ask for the chosen name.
  - MUST use "Full name". MUST NOT use "Christian name".
- Personal questions:
  - MUST offer "Prefer to self-describe" and "Prefer not to say". MUST NOT offer "Other".
  - MUST sort the choices alphabetically, with those two at the end.
  - Pronouns: ask "What are your pronouns?" with she/her/hers, they/them/theirs, he/him/his. MUST NOT write "preferred pronouns".
  - "Sexual orientation", MUST NOT write "sexual preference".
  - "Immigrants", MUST NOT write "illegals" or "aliens".

| Question | Choices |
|---|---|
| Gender | Agender, Cisgender, Genderfluid, Genderqueer, Intersex, Man, Non-binary, Transgender, Two-Spirit, Woman, and the two choices above. Not only male, female and other |
| Sexual orientation | Asexual, Bisexual, Gay, Lesbian, Queer, Straight, Unsure or questioning, and the two choices above |
| Race and ethnicity | Asian (East, South, Southeast), Black (African, African American, Caribbean), Indigenous, Hispanic/Latino, Middle Eastern, Pacific Islander, white, and the two choices above. Not the categories of the census, and not "Caucasian" |

```kotlin
var name by remember { mutableStateOf("") }
var pronouns by remember { mutableStateOf<Int?>(null) }

Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
    // Instructions come before the field. One field for the whole name, no rules about its form.
    Text("Use the name you want other members to see.")
    TextField(value = name, onValueChange = { name = it }, label = "Full name")

    Heading("What are your pronouns?", style = BaseTheme.typography.labelLarge)
    RadioGroup(
        options = listOf("She/her/hers", "They/them/theirs", "He/him/his", "Prefer to self-describe", "Prefer not to say"),
        selected = pronouns,
        onSelect = { pronouns = it },
    )
}
```

### Text and layout

- MUST write for a reading level of 6th grade (about 12 years).
- MUST NOT use slang, idioms, shortened words or very long sentences.
- MUST use headings in a logical order, without skipping a level.
- SHOULD keep lines at about 80 characters.
- MUST align text with the start edge. MUST NOT justify it.
- MUST NOT use strikethrough text. People who listen cannot hear it. For an old price write the words, such as "was $15"
  (the library's own rule).
- MUST check the contrast of text and background. See [Design process](../accessibility/design-process.md).
- SHOULD show people where they are in a flow with many pages. Web only: breadcrumbs.
- MUST make content work on phones and on large screens. People with low income mostly use phones.

### Pictures, icons, sound

- MUST describe pictures that matter. See [Alternative text](../accessibility/alternative-text.md).
- MUST NOT put text into a picture.
- MUST use emojis, avatars and icons only in addition to words. Not instead of words, not in front of important text, not inside a
  word.
- MUST have captions on videos, a transcript for sound and video, and SHOULD have audio descriptions. Add subtitles when the
  video is in another language.
- MUST show people of different backgrounds, skin tones, body sizes, hairstyles, clothes, abilities and religions, where people
  fit at all. Not only light skin, not only yellow emojis. LGBTQ people are not all white and without disability.
- MUST name skin tones exactly: dark brown, medium brown, beige, tan. MUST NOT write "nude" or "flesh-colored".
- MUST NOT use pink for women and blue for men, in charts or anywhere else. Use neutral [colors](../foundations/color.md).
- MUST put a content warning before content about racist or gender-based violence.
- MUST NOT imitate the dialect or slang of a group. Work with that group, and name them.

### Greetings

- MUST be neutral: "Welcome", "Hi everyone". MUST NOT be "Ladies and gentlemen", "Hey guys".
- MUST use "they/them/their" for a person whose pronouns you do not know: "A guest left their keys". Not "his/her".
- MUST NOT guess relations: "partner" or "spouse", not "wife" or "boyfriend".

## Words

### Technical words

| Write | Not |
|---|---|
| allowlist, blocklist | whitelist, blacklist |
| primary and secondary; main, original, parent | master and slave |
| legacy, exempted | grandfathered |
| placeholder value, sample value | dummy value |
| confidence check, final check, smoke test | sanity check |
| person-hours, work hours, engineering hours | man-hours |
| can, can't, did, didn't, could, couldn't | able, unable |
| expert, guide, coach, authority | guru, ninja, Sherpa, zen master |
| group, community, friends | tribe |
| meeting, chat, gathering | powwow |
| socialize (an idea) | evangelize |
| values fit | culture fit |
| role model, kindred spirit | spirit animal |

### Disability

Talk about people first ("people with disabilities"), unless a person describes themselves in another way.

| Write | Not |
|---|---|
| people with disabilities, disabled people | differently-abled, handicapped, crippled, special needs, the disabled |
| non-disabled person, person without a disability | able-bodied |
| is deaf, is blind | suffers from deafness |
| disability | impairment |
| cognitive disability | slow, special needs, the R-word |
| the exact diagnosis | high-functioning, low-functioning |
| nonspeaking | nonverbal, mute |
| person who uses a wheelchair | wheelchair-bound, confined to a wheelchair |
| person of short stature | dwarf, midget |
| person with a substance use disorder | addict, junkie, drug user, drug habit, drug abuse |
| died by suicide; attempted suicide | committed suicide; unsuccessful suicide |
| pregnancy loss | miscarriage |
| intense, absurd, unbelievable, unpredictable | crazy, insane, mental |
| silly, careless, foolish, ignorant | dumb, lame, stupid, moron |
| inappropriate | tone-deaf |
| organized, perfectionist | OCD |

### Race, ethnicity, culture

| Write | Not |
|---|---|
| Black, Indigenous, people of color | non-white |
| The exact group: Black, Indigenous, East Asian, South Asian, Southeast Asian | A broad word such as "people of color" or "Asian" when you mean one group |
| Indigenous person, Indigenous to (place) | Native American, American Indian, Indian |
| white (lowercase) | Caucasian, White |
| Black, Indigenous (capital letter) | black, indigenous |
| The same form for all: Black American, white American, Asian American | "American" for white people and double names for everyone else |
| Black, or African American, as the people say themselves | Both words as if they were the same |
| Hispanic (language: Spanish) or Latino (place: Latin America), whichever is right. Ask if unsure | Both as if they were the same |
| People, clothes and food described as they are | exotic |

### Gender

| Write | Not |
|---|---|
| folks, people, teammates, everyone | guys, ladies, men and women |
| woman, women | womxn |
| transgender people | transgendered people |
| all genders, different genders | both genders, the opposite gender |
| She is a woman | She identifies as a woman |

### Income and background

| Write | Not |
|---|---|
| people experiencing homelessness, unhoused people | the homeless, hobo |
| people with low income, people experiencing poverty | the poor, poor people, poverty-stricken |
| low-income neighborhood | ghetto, urban, inner city |
| people without a high school diploma | dropouts, people with little education |
| marginalized, oppressed, disenfranchised | at-risk |
| economically excluded, disinvested | underserved, under-resourced, vulnerable |
| advocate | voice for the voiceless |
| Global South, Global North | third world, first world, developing or developed country |
