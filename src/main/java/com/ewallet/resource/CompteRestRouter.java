package com.ewallet.resource;

import com.ewallet.model.Compte;
import com.ewallet.service.CompteService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * Couche RESSOURCE (RestRouter) : point d'entree REST du service.
 * Expose les operations du portefeuille en JSON avec les codes HTTP corrects.
 *
 * URLs (base : http://localhost:8080/portefeuille-electronique/api/comptes) :
 *   GET     /comptes                    -> liste tous les comptes (200)
 *   GET     /comptes/{id}               -> un compte (200) ou 404 si absent
 *   POST    /comptes                    -> creer un compte (201)
 *   PUT     /comptes/{id}/crediter      -> recharge un compte (200) ou 404/400
 *   PUT     /comptes/{id}/debiter       -> paiement sur un compte (200) ou 404/400
 *   POST    /comptes/{id}/virement/{destId} -> transfert entre comptes (200) ou 400/404
 *   DELETE  /comptes/{id}               -> supprime un compte (200) ou 404
 */
@Path("/comptes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CompteRestRouter {

    private final CompteService service = new CompteService();

    /** GET /comptes - liste tous les comptes */
    @GET
    public Response listAll() {
        return Response.ok(service.listAll()).build(); // 200
    }

    /** GET /comptes/{id} - consulter un compte */
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        Compte c = service.find(id);
        if (c == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"erreur\":\"Compte introuvable\"}").build(); // 404
        }
        return Response.ok(c).build(); // 200
    }

    /** POST /comptes - creer un compte */
    @POST
    public Response create(Compte compte) {
        if (compte == null || compte.getTitulaire() == null || compte.getTitulaire().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"erreur\":\"Titulaire requis\"}").build(); // 400
        }
        Compte created = service.create(compte);
        return Response.status(Response.Status.CREATED).entity(created).build(); // 201
    }

    /** PUT /comptes/{id}/crediter - rechargement du portefeuille */
    @PUT
    @Path("/{id}/crediter")
    public Response crediter(@PathParam("id") Long id, CrediterRequest req) {
        if (req == null || req.montant <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"erreur\":\"Montant invalide\"}").build(); // 400
        }
        Compte c = service.crediter(id, req.montant);
        if (c == null) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"erreur\":\"Compte introuvable\"}").build(); // 404
        }
        return Response.ok(c).build(); // 200
    }

    /** PUT /comptes/{id}/debiter - paiement sur le portefeuille */
    @PUT
    @Path("/{id}/debiter")
    public Response debiter(@PathParam("id") Long id, DebiterRequest req) {
        if (req == null || req.montant <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"erreur\":\"Montant invalide\"}").build(); // 400
        }
        Compte c = service.debiter(id, req.montant);
        if (c == null) {
            Compte exist = service.find(id);
            if (exist == null) {
                return Response.status(Response.Status.NOT_FOUND).entity("{\"erreur\":\"Compte introuvable\"}").build(); // 404
            }
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"erreur\":\"Solde insuffisant\"}").build(); // 400
        }
        return Response.ok(c).build(); // 200
    }

    /** POST /comptes/{id}/virement/{destId} - transfert entre utilisateurs */
    @POST
    @Path("/{id}/virement/{destId}")
    public Response virement(@PathParam("id") Long id, @PathParam("destId") Long destId, VirementRequest req) {
        if (req == null || req.montant <= 0) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"erreur\":\"Montant invalide\"}").build(); // 400
        }
        boolean ok = service.virement(id, destId, req.montant);
        if (!ok) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"erreur\":\"Virement impossible (comptes ou solde)\"}").build(); // 400
        }
        return Response.ok("{\"statut\":\"Virement effectue\"}").build(); // 200
    }

    /** DELETE /comptes/{id} - supprimer un compte */
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        boolean ok = service.delete(id);
        if (!ok) {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"erreur\":\"Compte introuvable\"}").build(); // 404
        }
        return Response.ok("{\"statut\":\"Compte supprime\"}").build(); // 200
    }

    // --- classes auxiliaires pour le corps des requetes JSON ---

    public static class CrediterRequest {
        public double montant;
    }

    public static class DebiterRequest {
        public double montant;
    }

    public static class VirementRequest {
        public double montant;
    }
}
