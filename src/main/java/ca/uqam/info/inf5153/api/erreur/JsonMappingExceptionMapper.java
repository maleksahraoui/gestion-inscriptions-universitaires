package ca.uqam.info.inf5153.api.erreur;

import com.fasterxml.jackson.databind.JsonMappingException;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Convertit les erreurs de structure ou de type JSON en reponses 400 au format JSON.
 */
@Provider
@Priority(Priorities.USER - 100)
public class JsonMappingExceptionMapper implements ExceptionMapper<JsonMappingException> {

    /**
     * Cree le gestionnaire des erreurs de conversion JSON.
     */
    public JsonMappingExceptionMapper() {
    }

    @Override
    public Response toResponse(JsonMappingException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErreurDto(400,
                        "La structure ou le type des donnees JSON est invalide"))
                .build();
    }
}
