import { Schema as S } from "effect";
import { Runtime, type Update } from "foldkit";
import { Document, HtmlBuilder } from "foldkit/html";
import { defineMessageUnion } from "foldkit/message";
declare global {
  interface Window {
    Android: { apps(): string; website(): void; launch(id: string): void };
  }
}
type App = { name: string; id: string; installed: number; icon: string };
const apps: App[] = JSON.parse(window.Android.apps());
const defaults = (names: string[]) => apps.filter((a) => names.includes(a.name)).map((a) => a.id);
export const Model = S.Struct({
  drawer: S.Boolean,
  query: S.String,
  newest: S.Boolean,
  pins: S.Array(S.String),
  dock: S.Array(S.String),
  columns: S.Number,
});
type Model = typeof Model.Type;
export const Message = defineMessageUnion({
  Drawer: {},
  Search: { value: S.String },
  Sort: {},
  Website: {},
  Grid: {},
  Launch: { id: S.String },
  Pin: { id: S.String, dock: S.Boolean },
});
type Message = typeof Message.Type;
export const init: Runtime.ApplicationInit<Model, Message> = () => ({
  model: {
    drawer: false,
    query: "",
    newest: true,
    columns: 4,
    pins: defaults([
      "Maps",
      "YouTube",
      "Photos",
      "Calendar",
      "Clock",
      "Files",
      "Settings",
      "Gmail",
    ]),
    dock: defaults(["Phone", "Chrome", "Messages", "Camera"]),
    ...JSON.parse(localStorage.getItem("layout") || "{}"),
  },
});
function save(model: Model) {
  const { pins, dock, newest, columns } = model;
  localStorage.setItem("layout", JSON.stringify({ pins, dock, newest, columns }));
  return { model };
}
export const update = (model: Model, m: Message) =>
  Message.match<Update.Return<Model, Message>>(m, {
    Drawer: () => ({ model: { ...model, drawer: !model.drawer, query: "" } }),
    Search: ({ value }) => ({ model: { ...model, query: value } }),
    Sort: () => save({ ...model, newest: !model.newest }),
    Grid: () => save({ ...model, columns: model.columns === 5 ? 3 : model.columns + 1 }),
    Launch: ({ id }) => {
      window.Android.launch(id);
      return { model };
    },
    Website: () => {
      window.Android.website();
      return { model };
    },
    Pin: ({ id, dock }) => {
      const key = dock ? "dock" : "pins",
        items = model[key];
      return save({
        ...model,
        [key]: items.includes(id) ? items.filter((x) => x !== id) : [...items, id],
      });
    },
  });
export const view = (m: Model, h: HtmlBuilder<Message>): Document => {
  const button = (label: string, msg: Message, c = "") =>
    h.button([h.Class(c), h.OnClick(msg)], [label]);
  const icon = (a: App) =>
    h.button(
      [h.Class("icon"), h.OnClick(Message.Launch({ id: a.id }))],
      [h.img([h.Src(a.icon), h.Alt(a.name)]), h.span([], [a.name])],
    );
  const row = (ids: readonly string[]) =>
    ids.flatMap((id) => apps.filter((a) => a.id === id)).map(icon);
  const list = apps
    .filter((a) => a.name.toLowerCase().includes(m.query.toLowerCase()))
    .sort((a, b) => (m.newest ? b.installed - a.installed : 0) || a.name.localeCompare(b.name));
  const grid = "grid cols" + m.columns;
  return {
    title: "NewAppHome",
    body: h.main(
      [h.Class(m.drawer ? "drawer" : "home")],
      m.drawer
        ? [
            h.header(
              [],
              [
                h.input([
                  h.Placeholder("Search apps"),
                  h.Value(m.query),
                  h.OnInput((value) => Message.Search({ value })),
                ]),
                button("Done", Message.Drawer(), "close"),
              ],
            ),
            h.div(
              [h.Class("tools")],
              [
                button(m.newest ? "↓ Newest installed" : "A – Z", Message.Sort()),
                button(m.columns + " columns", Message.Grid()),
              ],
            ),
            h.section(
              [h.Class(grid)],
              list.map((a) =>
                h.div(
                  [],
                  [
                    icon(a),
                    ...[false, true].map((dock) =>
                      button(
                        dock ? "Dock" : "Pin",
                        Message.Pin({ id: a.id, dock }),
                        (dock ? m.dock : m.pins).includes(a.id) ? "on" : "off",
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ]
        : [
            h.header(
              [],
              [
                h.strong(
                  [],
                  [
                    new Date().toLocaleDateString("en-US", {
                      weekday: "long",
                      month: "short",
                      day: "numeric",
                    }),
                  ],
                ),
                button("+ Website", Message.Website()),
              ],
            ),
            h.section([h.Class(grid)], row(m.pins)),
            h.footer(
              [],
              [
                button("⌃   All apps", Message.Drawer(), "all"),
                h.div([h.Class("dock")], row(m.dock)),
              ],
            ),
          ],
    ),
  };
};
