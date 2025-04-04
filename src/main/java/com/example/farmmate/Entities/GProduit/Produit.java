package com.example.farmmate.Entities.GProduit;
import com.example.farmmate.Entities.Guser.Agriculteur;
import com.example.farmmate.Entities.Guser.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.sql.Date;

@Getter
@Setter
@NoArgsConstructor // constr par default
@AllArgsConstructor // constructeur par
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE) // mathouthech privee
@Entity
public class Produit {
    @Id // cle prim
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProduit ;
    private String nomProduit;
    private int stockProduit ;
    private  int prixProduit;
    private Date dateFa ;
    private Date dateExp ;
    private String imageProduit ;
    @Enumerated(EnumType.STRING)
    private StatusProduit statusProduit;
    @Enumerated(EnumType.STRING)
    private CategorieProduit categorieProduit;
    @JoinColumn(name = "id_panier") // Nom de la colonne de la clé étrangère
    private  int quantitePanier ;


    @ManyToOne
    @JsonBackReference
     Panier panier;
     @ManyToOne
     Agriculteur agriculteur ;


}
