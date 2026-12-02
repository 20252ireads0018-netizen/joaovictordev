package br.com.ifba.infrastructure.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Superclasse de todas as entidades persistentes. Concentra o identificador,
 * para que nenhuma entidade precise declarar o proprio id. O setter continua
 * porque as telas e os Fakes dos testes atribuem o id (ver README da atividade 24).
 */
@MappedSuperclass
@ToString
@EqualsAndHashCode
public abstract class PersistenceEntity {

    @Getter
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
