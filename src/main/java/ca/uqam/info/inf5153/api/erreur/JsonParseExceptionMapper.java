package ca.uqam.info.inf5153.api.erreur;

import com.fasterxml.jackson.core.JsonParseException;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Convertit les erreurs de syntaxe JSON en reponses 400 au format JSON.
 */
@Provider
@Priority(Priorities.USER - 100)
public class JsonParseExceptionMapper implements ExceptionMapper<JsonParseException> {

    /**
     * Cree le gestionnaire des erreurs de syntaxe JSON.
     */
    public JsonParseExceptionMapper() {
    }

    @Override
    public Response toResponse(JsonParseException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErreurDto(400, "Le document JSON est mal forme"))
                .build();
    }
}
