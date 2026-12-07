import React, { useEffect, useState } from "react";

export function Ps1ControllerIcon({ size = 28 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 16 16" shapeRendering="crispEdges">
      <rect x="2" y="5" width="12" height="5" fill="#dfd0b4" />
      <rect x="1" y="7" width="3" height="5" fill="#c1ab85" />
      <rect x="12" y="7" width="3" height="5" fill="#c1ab85" />
      <rect x="3" y="6" width="1" height="3" fill="#232729" />
      <rect x="2" y="7" width="3" height="1" fill="#232729" />
      <rect x="11" y="6" width="1" height="1" fill="#4c7c7c" />
      <rect x="12" y="7" width="1" height="1" fill="#c95b52" />
      <rect x="10" y="7" width="1" height="1" fill="#b89352" />
      <rect x="11" y="8" width="1" height="1" fill="#5e8c9e" />
      <rect x="6" y="7" width="1" height="1" fill="#5c5852" />
      <rect x="8" y="7" width="1" height="1" fill="#5c5852" />
    </svg>
  );
}

export function RetroPcIcon({ size = 28 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 16 16" shapeRendering="crispEdges">
      <rect x="2" y="2" width="12" height="9" fill="#dfd0b4" />
      <rect x="3" y="3" width="10" height="7" fill="#1e2425" />
      <rect x="4" y="4" width="6" height="1" fill="#7aa3a3" />
      <rect x="4" y="6" width="8" height="1" fill="#d97870" />
      <rect x="5" y="11" width="6" height="1" fill="#a8926d" />
      <rect x="2" y="12" width="12" height="2" fill="#dfd0b4" />
      <rect x="10" y="12" width="3" height="1" fill="#232729" />
    </svg>
  );
}

export function TrophyIcon({ size = 28 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 16 16" shapeRendering="crispEdges">
      <rect x="4" y="2" width="8" height="6" fill="#dfd0b4" />
      <rect x="2" y="3" width="2" height="3" fill="#c1ab85" />
      <rect x="12" y="3" width="2" height="3" fill="#c1ab85" />
      <rect x="6" y="8" width="4" height="3" fill="#c1ab85" />
      <rect x="4" y="11" width="8" height="2" fill="#c95b52" />
    </svg>
  );
}

export function JoystickIcon({ size = 28 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 16 16" shapeRendering="crispEdges">
      {/* Esfera vermelha do manche */}
      <rect x="6" y="2" width="4" height="4" fill="#c95b52" />
      <rect x="7" y="2" width="1" height="1" fill="#f0b2ad" />
      {/* Haste metálica */}
      <rect x="7" y="6" width="2" height="4" fill="#dfd0b4" />
      {/* Base do joystick */}
      <rect x="2" y="10" width="12" height="4" fill="#4c7c7c" />
      <rect x="2" y="10" width="12" height="1" fill="#7aa3a3" />
      <rect x="2" y="13" width="12" height="1" fill="#263838" />
      {/* Botão arcade na base */}
      <rect x="11" y="9" width="2" height="1" fill="#d97870" />
    </svg>
  );
}

export function PlayerAvatarIcon({ size = 28 }) {
  return (
    <svg width={size} height={size} viewBox="0 0 16 16" shapeRendering="crispEdges">
      <rect x="5" y="2" width="6" height="2" fill="#5c4738" />
      <rect x="5" y="4" width="6" height="5" fill="#ebd9be" />
      <rect x="6" y="5" width="1" height="1" fill="#1e2425" />
      <rect x="9" y="5" width="1" height="1" fill="#1e2425" />
      <rect x="4" y="9" width="8" height="5" fill="#c95b52" />
    </svg>
  );
}

const ALIASES_JOGOS = {
  "gta-6": "gta-vi",
  "mario-odissey": "super-mario-odissey",
  "mario-odyssey": "super-mario-odissey",
  "red-read-2": "red-dead-redemption-2",
  "red-dead-2": "red-dead-redemption-2",
};

const EXTENSOES_SUPORTADAS = ["jpg", "jpeg", "png", "webp"];

export function slugifyGame(nomeJogo) {
  const base = (nomeJogo || "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/(^-|-$)/g, "");

  return ALIASES_JOGOS[base] || base;
}

export function GameCoverIcon({ jogo, size = 34 }) {
  const [indiceExt, setIndiceExt] = useState(0);
  const slug = slugifyGame(jogo);

  useEffect(() => {
    setIndiceExt(0);
  }, [slug]);

  const extAtual = EXTENSOES_SUPORTADAS[indiceExt];

  if (slug && extAtual) {
    return (
      <img
        src={`/games/${slug}.${extAtual}`}
        alt={jogo}
        width={size}
        height={size}
        onError={() => setIndiceExt((prev) => prev + 1)}
        style={{
          width: size,
          height: size,
          minWidth: size,
          flexShrink: 0,
          objectFit: "cover",
          borderRadius: 6,
          border: "1px solid rgba(193, 171, 133, 0.45)",
        }}
      />
    );
  }

  const iniciais = (jogo || "JG").slice(0, 2).toUpperCase();
  return (
    <div
      style={{
        width: size,
        height: size,
        minWidth: size,
        flexShrink: 0,
        borderRadius: 6,
        background: "rgba(25, 27, 28, 0.78)",
        border: "1px solid rgba(193, 171, 133, 0.4)",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        fontFamily: "var(--font-display)",
        fontWeight: 700,
        fontSize: size > 36 ? "0.9rem" : "0.68rem",
        color: "#dfd0b4",
      }}
    >
      {iniciais}
    </div>
  );
}