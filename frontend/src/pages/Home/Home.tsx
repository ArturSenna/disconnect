import { useEffect, useState } from "react";
import type { Evento, EventoRecomendadoIA } from "@/types";
import { useAuth } from "@/contexts/AuthContext";
import { eventoService } from "@/services/eventoService";
import { iaService } from "@/services/iaService";
import { EventCard } from "@/components/EventCard";
import styles from "./Home.module.css";

export function HomePage() {
  const { user } = useAuth();

  const [eventos, setEventos] = useState<Evento[]>([]);
  const [loading, setLoading] = useState(true);

  const [recomendacoes, setRecomendacoes] = useState<EventoRecomendadoIA[]>([]);
  const [iaMensagem, setIaMensagem] = useState("");
  const [iaLoading, setIaLoading] = useState(true);

  useEffect(() => {
    eventoService.list().then((data) => {
      setEventos(data);
      setLoading(false);
    });
  }, []);

  useEffect(() => {
    if (!user?.token) {
      setIaLoading(false);
      return;
    }

    setIaLoading(true);

    iaService
      .recomendarEventos(user.token, 3)
      .then((data) => {
        setRecomendacoes(data.recomendacoes ?? []);
        setIaMensagem(data.mensagem ?? "");
      })
      .catch((error) => {
        setIaMensagem(
          error instanceof Error
            ? error.message
            : "Não foi possível gerar recomendações inteligentes.",
        );
      })
      .finally(() => setIaLoading(false));
  }, [user?.token]);

  return (
    <div>
      <section className={styles.aiSection}>
        <div className={styles.aiSectionHeader}>
          <span className={`material-symbols-outlined ${styles.aiIcon}`}>
            auto_awesome
          </span>

          <div>
            <h2 className={styles.aiTitle}>Recomendados para você</h2>
            <p className={styles.aiSubtitle}>
              Eventos selecionados pela IA com base no seu perfil, hobbies,
              localização e nível.
            </p>
          </div>
        </div>

        {iaLoading ? (
          <p className={styles.aiMessage}>Gerando recomendações...</p>
        ) : recomendacoes.length > 0 ? (
          <div className={styles.recommendationGrid}>
            {recomendacoes.map(({ evento, pontuacao, motivo, sinais }) => (
              <article key={evento.id} className={styles.recommendationCard}>
                <EventCard evento={evento} />

                <div className={styles.recommendationInfo}>
                  <strong>{pontuacao}% compatível</strong>
                  <p>{motivo}</p>

                  {sinais?.length > 0 && (
                    <ul>
                      {sinais.slice(0, 3).map((sinal) => (
                        <li key={sinal}>{sinal}</li>
                      ))}
                    </ul>
                  )}
                </div>
              </article>
            ))}
          </div>
        ) : (
          <p className={styles.aiMessage}>
            {iaMensagem ||
              "Complete seu perfil e participe de eventos para receber melhores recomendações."}
          </p>
        )}
      </section>

      <h1 className={styles.title}>Eventos disponíveis</h1>

      {loading ? (
        <p className={styles.loading}>Carregando...</p>
      ) : (
        <div className={styles.grid}>
          {eventos.map((evento) => (
            <EventCard key={evento.id} evento={evento} />
          ))}
        </div>
      )}
    </div>
  );
}
