import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "@/contexts/AuthContext";
import { usuarioService } from "@/services/usuarioService";
import styles from "./Profile.module.css";

export function EditProfilePage() {
  const { user, updateUser } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    nome: user?.nome ?? "",
    email: user?.email ?? "",
    dataNascimento: user?.dataNascimento ?? "",
    biografia: user?.biografia ?? "",
    urlFoto: user?.urlFoto ?? "",
    localizacao: user?.localizacao ?? "",
    hobbies: (user?.hobbies ?? []).join(", "),
    nivelExperiencia: formatNivelExperiencia(user?.nivelExperiencia),
  });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  const currentUser = user;

  if (!currentUser) {
    return null;
  }

  function handleChange(
    event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>,
  ) {
    setForm((previous) => ({
      ...previous,
      [event.target.name]: event.target.value,
    }));
  }

  async function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    const usuario = currentUser;
    if (!usuario) return;

    setError("");

    const dataNascimento = form.dataNascimento.trim() || undefined;
    if (dataNascimento) {
      const idade = calcularIdade(dataNascimento);
      if (idade === undefined || idade < 12) {
        setError("Informe uma data de nascimento válida a partir de 12 anos.");
        return;
      }
    }

    if (!usuario.token) {
      setError("Sessão expirada. Entre novamente para editar o perfil.");
      return;
    }

    setSubmitting(true);
    try {
      const updatedUser = await usuarioService.atualizarPerfil(
        usuario.id,
        {
          nome: form.nome.trim(),
          email: form.email.trim(),
          dataNascimento,
          biografia: form.biografia.trim(),
          urlFoto: form.urlFoto.trim(),
          localizacao: form.localizacao.trim(),
          hobbies: parseHobbies(form.hobbies),
          nivelExperiencia: parseNivelExperiencia(form.nivelExperiencia),
        },
        usuario.token,
      );
      updateUser(updatedUser);
      navigate("/profile");
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Erro ao atualizar perfil.",
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <main className={styles.page}>
      <div className={styles.formHeader}>
        <Link to="/profile" className={styles.backLink}>
          <span className="material-symbols-outlined">arrow_back</span>
          Voltar
        </Link>
        <h1>Editar perfil</h1>
      </div>

      <form className={styles.form} onSubmit={handleSubmit}>
        {error && <p className={styles.error}>{error}</p>}

        <label>
          Nome
          <input
            type="text"
            name="nome"
            value={form.nome}
            onChange={handleChange}
            required
          />
        </label>

        <label>
          E-mail
          <input
            type="email"
            name="email"
            value={form.email}
            onChange={handleChange}
            required
          />
        </label>

        <label>
          Data de nascimento
          <input
            type="date"
            name="dataNascimento"
            value={form.dataNascimento}
            onChange={handleChange}
          />
        </label>

        <label>
          URL da foto
          <input
            type="url"
            name="urlFoto"
            value={form.urlFoto}
            onChange={handleChange}
            placeholder="https://..."
          />
        </label>

        <label>
          Localização
          <input
            type="text"
            name="localizacao"
            value={form.localizacao}
            onChange={handleChange}
            maxLength={100}
          />
        </label>

        <label>
          Biografia
          <textarea
            name="biografia"
            rows={5}
            value={form.biografia}
            onChange={handleChange}
            maxLength={300}
          />
        </label>

        <label>
          Hobbies e interesses
          <input
            type="text"
            name="hobbies"
            value={form.hobbies}
            onChange={handleChange}
            placeholder="Tênis, Corrida, Xadrez"
          />
        </label>

        <label>
          Níveis de experiência
          <textarea
            name="nivelExperiencia"
            rows={4}
            value={form.nivelExperiencia}
            onChange={handleChange}
            placeholder="Tênis: Avançado&#10;Corrida: Intermediário"
          />
        </label>

        <button
          type="submit"
          className={styles.primaryButton}
          disabled={submitting}
        >
          <span className="material-symbols-outlined">save</span>
          {submitting ? "Salvando..." : "Salvar alterações"}
        </button>
      </form>
    </main>
  );
}

function parseHobbies(value: string): string[] {
  return value
    .split(",")
    .map((hobby) => hobby.trim())
    .filter(Boolean);
}

function parseNivelExperiencia(value: string): Record<string, string> {
  return value
    .split("\n")
    .map((line) => line.trim())
    .filter(Boolean)
    .reduce<Record<string, string>>((levels, line) => {
      const [hobby, ...nivelParts] = line.split(":");
      const nivel = nivelParts.join(":").trim();

      if (hobby?.trim() && nivel) {
        levels[hobby.trim()] = nivel;
      }

      return levels;
    }, {});
}

function formatNivelExperiencia(
  nivelExperiencia?: Record<string, string>,
): string {
  return Object.entries(nivelExperiencia ?? {})
    .map(([hobby, nivel]) => `${hobby}: ${nivel}`)
    .join("\n");
}

function calcularIdade(dataNascimento: string): number | undefined {
  const nascimento = new Date(`${dataNascimento}T00:00:00`);
  if (Number.isNaN(nascimento.getTime()) || nascimento > new Date()) {
    return undefined;
  }

  const hoje = new Date();
  let idade = hoje.getFullYear() - nascimento.getFullYear();
  const aniversarioAindaNaoChegou =
    hoje.getMonth() < nascimento.getMonth() ||
    (hoje.getMonth() === nascimento.getMonth() &&
      hoje.getDate() < nascimento.getDate());

  if (aniversarioAindaNaoChegou) {
    idade -= 1;
  }

  return idade;
}
