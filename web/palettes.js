(function () {
  const PALETTES = {
    blue: { s1: "#020024", s2: "#060638", s3: "#0369A1", s4: "#0099CC", s5: "#00D4FF", s6: "#E0F8FF", lightText: true },
    green: { s1: "#052E16", s2: "#065F46", s3: "#059669", s4: "#10B981", s5: "#6EE7B7", s6: "#ECFDF5", lightText: true },
    orange: { s1: "#431407", s2: "#9A3412", s3: "#EA580C", s4: "#F97316", s5: "#FDBA74", s6: "#FFF7ED", lightText: true },
    yellow: { s1: "#422006", s2: "#A16207", s3: "#EAB308", s4: "#FACC15", s5: "#FDE047", s6: "#FEFCE8", lightText: false },
    red: { s1: "#450A0A", s2: "#991B1B", s3: "#DC2626", s4: "#EF4444", s5: "#FCA5A5", s6: "#FEF2F2", lightText: true },
    black: { s1: "#05070B", s2: "#111827", s3: "#1F2937", s4: "#374151", s5: "#9CA3AF", s6: "#F3F4F6", lightText: true },
    water_blue: { s1: "#083344", s2: "#0E7490", s3: "#06B6D4", s4: "#22D3EE", s5: "#67E8F9", s6: "#ECFEFF", lightText: true },
    white: { s1: "#475569", s2: "#94A3B8", s3: "#E2E8F0", s4: "#F8FAFC", s5: "#FFFFFF", s6: "#FFFFFF", lightText: false },
    purple: { s1: "#2E1065", s2: "#5B21B6", s3: "#7C3AED", s4: "#A855F7", s5: "#D8B4FE", s6: "#FAF5FF", lightText: true },
    pink: { s1: "#500724", s2: "#9D174D", s3: "#DB2777", s4: "#EC4899", s5: "#F9A8D4", s6: "#FDF2F8", lightText: true },
    cherry_cola: { s1: "#2B010B", s2: "#540012", s3: "#8F001A", s4: "#D4193C", s5: "#FF6B7A", s6: "#FFE7EA", lightText: true },
    glacier_blue: { s1: "#0A1F44", s2: "#0D3E7C", s3: "#1579E6", s4: "#5BAFF9", s5: "#B9DEFF", s6: "#EAF6FF", lightText: true },
    pistachio: { s1: "#1B3B1A", s2: "#2E5D2C", s3: "#5B8F43", s4: "#8FCF6A", s5: "#C7E9A5", s6: "#F3FBE6", lightText: true },
    lavender: { s1: "#4B2E83", s2: "#6C44D9", s3: "#9671F6", s4: "#BCA6FF", s5: "#DDD0FF", s6: "#F5F2FF", lightText: true },
    tropical_aqua: { s1: "#004D4D", s2: "#007E7A", s3: "#00B3A6", s4: "#34DCC7", s5: "#A6F4EA", s6: "#E8FFFB", lightText: true },
    ruby_red: { s1: "#5B0A14", s2: "#8F0417", s3: "#E11D3A", s4: "#FF4757", s5: "#FFA3AE", s6: "#FFE8EB", lightText: true },
    desert_sand: { s1: "#3E2A1F", s2: "#6B4426", s3: "#A0673A", s4: "#D9A870", s5: "#F4D9B6", s6: "#FFF6E8", lightText: true },
    electric_cyan: { s1: "#001F2E", s2: "#003E5C", s3: "#007EA7", s4: "#00C2FF", s5: "#7BEFFF", s6: "#E6FCFF", lightText: true },
    olive_luxe: { s1: "#2B3A0A", s2: "#4D6B17", s3: "#7A9F2A", s4: "#B4D658", s5: "#D9EC9A", s6: "#F5FAE6", lightText: true },
    peach_sorbet: { s1: "#7A2E1E", s2: "#C24D33", s3: "#FF7A59", s4: "#FFA98A", s5: "#FFD6C2", s6: "#FFF4EF", lightText: true },
    midnight_emerald: { s1: "#071D16", s2: "#0E3B2E", s3: "#174D38", s4: "#2E7D5B", s5: "#5EBE97", s6: "#D6F7E8", lightText: true },
    cyber_lime: { s1: "#132607", s2: "#274D0E", s3: "#4C9A17", s4: "#8AE62E", s5: "#C6F77B", s6: "#F2FFE0", lightText: false },
    amethyst: { s1: "#24103D", s2: "#4B1E7A", s3: "#7038A5", s4: "#A56DE2", s5: "#D6B6F5", s6: "#F3E8FF", lightText: true },
    teal_ocean: { s1: "#062C30", s2: "#0B6B6E", s3: "#0FA3A8", s4: "#2ED4C7", s5: "#82ECE4", s6: "#D9FAF6", lightText: true },
    champagne_gold: { s1: "#2E1A05", s2: "#5C3311", s3: "#A66B2E", s4: "#D1A450", s5: "#F2D7A4", s6: "#FFF5E1", lightText: true },
    royal_sapphire: { s1: "#091747", s2: "#0D2C8E", s3: "#1746A2", s4: "#3B82F6", s5: "#7DB2FF", s6: "#E6F0FF", lightText: true },
  };

  function get(key, fallback) {
    const k = String(key || "").trim().toLowerCase();
    return PALETTES[k] || PALETTES[fallback || "blue"];
  }

  function applyTheme(cfg, isDark) {
    const root = document.documentElement;
    const theme = get(cfg.app_theme_key, "blue");
    const buy = get(cfg.buy_button_color_key, "green");
    const badge = get(cfg.price_badge_color_key, "orange");

    const surface = ["liquid_glass", "glassmorphism", "claymorphism", "neomorphism", "minimalism"].includes(
      String(cfg.ui_surface_style || "").toLowerCase()
    )
      ? String(cfg.ui_surface_style).toLowerCase()
      : "liquid_glass";

    const btnStyle = ["liquid_glass", "clay_3d", "neon_rim", "neumorph", "minimal_flat"].includes(
      String(cfg.button_style || "").toLowerCase()
    )
      ? String(cfg.button_style).toLowerCase()
      : "liquid_glass";

    root.setAttribute("data-theme", isDark ? "dark" : "light");
    root.setAttribute("data-surface", surface);
    root.setAttribute("data-btn", btnStyle);
    root.setAttribute("data-nav", String(Math.max(1, Math.min(20, Number(cfg.nav_bar_style || 1)))));

    root.style.setProperty("--p1", theme.s1);
    root.style.setProperty("--p2", theme.s2);
    root.style.setProperty("--p3", theme.s3);
    root.style.setProperty("--p4", theme.s4);
    root.style.setProperty("--p5", theme.s5);
    root.style.setProperty("--p6", theme.s6);
    root.style.setProperty("--accent", isDark ? theme.s4 : theme.s3);
    root.style.setProperty("--accent-bright", isDark ? theme.s5 : theme.s4);
    root.style.setProperty("--accent-deep", theme.s2);
    root.style.setProperty("--accent-glow", theme.s5);

    const buyKey = String(cfg.buy_button_color_key || "green").toLowerCase();
    root.style.setProperty("--buy-1", buyKey === "white" ? "#FFFFFF" : buyKey === "black" ? "#1F2937" : buy.s4);
    root.style.setProperty("--buy-2", buyKey === "white" ? "#E2E8F0" : buyKey === "black" ? "#05070B" : buy.s3);
    root.style.setProperty("--buy-text", buy.lightText ? "#FFFFFF" : "#0B192C");

    const badgeKey = String(cfg.price_badge_color_key || "orange").toLowerCase();
    root.style.setProperty("--badge-1", badgeKey === "white" ? "#FFFFFF" : badgeKey === "black" ? "#1F2937" : badge.s4);
    root.style.setProperty("--badge-2", badgeKey === "white" ? "#E2E8F0" : badgeKey === "black" ? "#05070B" : badge.s3);
    root.style.setProperty("--badge-text", badge.lightText ? "#FFFFFF" : "#0B192C");
  }

  window.COIMAX_THEME = { PALETTES, applyTheme };
})();
