import { NavLink } from "react-router-dom";
import styles from "./BottomNav.module.css";
import { useAuth } from "@/contexts/AuthContext";

const NAV_ITEMS = [
  { to: "/", icon: "home", label: "Início" },
  { to: "/search", icon: "search", label: "Pesquisar" },
  { to: "/events/create", icon: "add_box", label: "Criar Evento" },
  { to: "/events", icon: "event", label: "Eventos" },
  { to: "/profile", icon: "account_circle", label: "Perfil" },
] as const;

export function BottomNav() {
  const { user } = useAuth();

  const navItems = [
    ...NAV_ITEMS,
    ...(user?.isAdmin
      ? [{ to: "/admin", icon: "admin_panel_settings", label: "Admin" }]
      : []),
  ];

  return (
    <nav className={styles.nav}>
      {navItems.map((item) => (
        <NavLink
          key={item.to}
          to={item.to}
          end={item.to === "/" || item.to === "/events"}
          className={({ isActive }) =>
            `${styles.item} ${isActive ? styles.active : ""}`
          }
          title={item.label}
        >
          <span className="material-symbols-outlined">{item.icon}</span>
        </NavLink>
      ))}
    </nav>
  );
}
