# Meridian Warm — 经线之暖

> A design philosophy proposed for 步履不停 — a travel-social application currently held back by five competing primary colors, two idle UI frameworks, and units that disagree with themselves.

---

## The Movement

**Meridian Warm** treats the screen as a cartographer's field journal — a surface where the discipline of longitude meets the warmth of a horizon at dusk. Information is not decorated; it is *surveyed*. Every element earns its coordinates the way a landmark earns its place on a map: through quiet, repeatable, systematic placement. The result must read as though someone at the absolute top of their field spent countless hours aligning each line to an invisible grid, then painstakingly softened the grid with human warmth until the system disappeared and only the journey remained.

**Space is the primary material.** Generous, breathable negative space is not emptiness — it is the air between waypoints. Cards float on a paper-cream field with deliberate margin; lists carry the rhythm of well-spaced milestones, never the claustrophobia of stacked rows. A single horizon line organizes every composition, dividing sky from ground, intention from detail. This restraint is the hardest thing to fake; it demands master-level judgment about what to leave out, and the final work must look labored over precisely because so much was refused.

**Color resolves into one warm horizon.** A single terracotta-ochre primary — the color of sunset on a weathered trail — anchored by paper cream, ink charcoal, and a single cool sage for stillness. No neon. No second accent that competes. The five colors that currently fracture this application (orange, blue, blue, green, cyan) collapse into one disciplined palette where warmth is the signature and every hue serves the horizon. Achieving this chromatic unity requires painstaking calibration — the kind of tonal control that separates a museum wall from a clearance bin.

**Scale is systematic, rhythm is longitude.** One type scale, one radius scale, one spacing scale — all derived from the grid, all expressed in a single unit. Meridian lines run vertically through the layout like longitudes on a globe, establishing a rhythm the eye follows without knowing why. Coordinates, labels, and reference markers appear as quiet mono-typography, suggesting this could be a specimen plate from an imaginary discipline that documents something as ephemeral as a journey with the reverence usually reserved for observable phenomena.

**Composition holds the paradox.** The analytical language of measurement — grids, coordinates, clinical labels — is used to express something deeply human: the warmth of setting out, the calm of arriving. Every alignment is the product of countless refinements; every margin is deliberate; nothing overlaps, nothing falls off the page. The work must appear meticulously crafted, the product of deep expertise, as if it were about to be displayed in a museum. That is the standard. Nothing less.

---

## How it answers this project (微信小程序端)

本项目为 uniapp 编译到 **mp-weixin** 的纯小程序应用，治理模型与 web 完全不同。所有动作必须落在小程序的真实结构上：

- **自定义 tabbar 的激活色** → `tabbarPages/index-shell.vue` 第 62 行硬编码 `#FF5000`，与首页主色 `#FF6B35` 是两个不同的橙。收束为单一 `$warm-horizon`，tabbar / 主按钮 / 主标题强调色共用一个 token。
- **全局 `navigationStyle: custom`** → 所有页面顶部自绘，依赖 `vuex_status_bar_height` / `vuex_custom_bar_height`（tuniao 的 `updateCustomBarInfo`）。需统一一套自定义导航栏组件，背景 = `$warm-paper`，标题 = `$warm-ink`，避免每个页面各画一个。
- **`navigationBarBackgroundColor` 五种颜色** → pages.json 里 `#F6f7f8` / `#694d9f` / `#FFF8F0` / `#f6f7f8` / `#FFFFFF` 各写各的（虽然 custom 模式下大多不生效，但 default 模式的页面会暴露分裂）。统一为 `$warm-paper` 或 `$warm-cream`。
- **px / rpx 混用是硬伤，不是风格** → 小程序里 rpx 是原生单位（750rpx = 屏宽），px 会导致大屏小屏错位。`circle.vue` 等页面的 px 必须逐处换算为 rpx，这是适配 bug 修复，不是可选优化。
- **三套样式体系（uni.scss + uView + tuniao）** → 选定保留 tuniao（因为 customBar 计算依赖它），逐步释放 uView。在 `uni.scss` 里定死 5 个变量：`$warm-ink` / `$warm-horizon` / `$warm-paper` / `$warm-sage` / `$radius-scale`，全站强制引用。
- **首页 home.vue 1932 行、circle.vue 1819 行** → 单文件过大，逼近小程序单页 wxss/wxml 体积红线。拆分为子组件，既是性能优化也是可维护性优化。
- **分包结构已就绪** → 20+ 子包（routePages / hotelPages / foodPages / circlePages / preferredPages / minePages / taxiPages / walletPages / shop / weatherPages …），结构健康。视觉收束时按分包逐个归化即可，风险隔离良好。

**五主色 → 一地平线**：`#FF6B35`（首页橙）/ `#FF5000`（tabbar 橙）/ `#2563eb`（路线蓝）/ `#007aff`（酒店蓝）/ `#10b981`（美食绿）/ `#00FFC8`（圈子霓虹）/ `#694d9f`（我的紫棕）→ 全部收束为「暖陶土 + 奶油纸 + 墨炭 + 单点冷灰绿」的单一暖色体系。

The philosophy does not dictate pixels. It dictates *discipline*. The next hand that touches these screens interprets it — but interprets within one warm, gridded, meticulously crafted horizon, rendered in rpx on the mp-weixin runtime.
