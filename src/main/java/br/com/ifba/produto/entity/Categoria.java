package br.com.ifba.produto.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Categoria de produto (ex.: Perifericos, Monitores). Criada na migration V2;
 * a restricao UNIQUE em nome vem da V3.
 */
@Entity
@Table(name = "categoria")
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Categoria extends PersistenceEntity {

    @Getter
    @Setter
    @Column(nullable = false, length = 80, unique = true)
    private String nome;
}
