package se.fk.github.rimfrost.identitetprenumeration.presentation.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import se.fk.github.rimfrost.identitetprenumeration.application.IdentitetUppdateradService;
import se.fk.rimfrost.service.identitet.prenumeration.test.jaxrsspec.controllers.generatedsource.TestControllerApi;
import se.fk.rimfrost.service.identitet.prenumeration.test.jaxrsspec.controllers.generatedsource.model.TriggerRequest;

/**
 * Implements the test endpoint for manually triggering an identitet-uppdaterad event.
 * Only intended for use in test and demo environments (FR-03).
 */
@ApplicationScoped
@Path("/")
public class TestController implements TestControllerApi
{

   @Inject
   IdentitetUppdateradService identitetUppdateradService;

   /**
    * Triggers an IdentitetUppdateradEvent for the given individ (typId/varde) (FR-03).
    *
    * @param triggerRequest the trigger request containing the individ as an Idtyp
    */
   @Override
   public void triggerIdentitetDataChanged(TriggerRequest triggerRequest)
   {
      var individ = triggerRequest.getIndivid();
      identitetUppdateradService.triggerIdentitetUppdaterad(individ.getTypId(), individ.getVarde());
   }
}
