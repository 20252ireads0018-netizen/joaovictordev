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
 * para que nenhuma entidade precise declarar o proprio id.
 *
 * O id entra no equals/hashCode: assim dois produtos diferentes com os mesmos
 * dados nao viram "iguais".
 *
 * O setter do id continua existindo porque as telas (editar/excluir pela linha
 * selecionada) e os Fakes dos testes atribuem o id; tira-lo obrigaria a mudar
 * os testes, o que a Task 03 nao permite.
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
