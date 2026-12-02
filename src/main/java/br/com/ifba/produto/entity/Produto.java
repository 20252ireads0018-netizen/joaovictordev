package br.com.ifba.produto.entity;

import br.com.ifba.infrastructure.entity.PersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Produto do estoque da loja (PGCD). A tabela e criada pela migration V1
 * (db/migration/V1__cria_tabela_produto.sql); a coluna categoria_id vem da V2
 * e a chave estrangeira da V3.
 *
 * categoria fica fora do toString e do equals: ela e LAZY, e tocar nela fora
 * da sessao do Hibernate lanca LazyInitializationException.
 */
@Entity
@Table(name = "produto")
@NoArgsConstructor
@AllArgsConstructor
@ToString(callSuper = true, exclude = "categoria")
@EqualsAndHashCode(callSuper = true, exclude = "categoria")
public class Produto extends PersistenceEntity {

    @Getter
    @Setter
    @Column(nullable = false, length = 120)
    private String nome;

    @Getter
    @Setter
    @Column(length = 120)
    private String fornecedor;

    @Getter
    @Setter
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal preco;

    @Getter
    @Setter
    @Column(nullable = false)
    private int estoque;

    @Getter
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    /** Usado pela tela e pelos testes: produto ainda sem categoria. */
    public Produto(String nome, String fornecedor, BigDecimal preco, int estoque) {
        this(nome, fornecedor, preco, estoque, null);
    }
}
