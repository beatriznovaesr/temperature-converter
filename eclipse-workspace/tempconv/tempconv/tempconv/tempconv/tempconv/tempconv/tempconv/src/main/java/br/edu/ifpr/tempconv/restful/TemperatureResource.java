package br.edu.ifpr.tempconv.restful;


import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.ifpr.tempconv.model.Temperature;
import br.edu.ifpr.tempconv.model.types.TemperatureTypes;
import br.edu.ifpr.tempconv.repository.TemperatureMongoRepository;
import br.edu.ifpr.tempconv.utils.TemperatureConverter;
import br.edu.ifpr.tempconv.utils.TemperatureUtils;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.GenericEntity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("temperatures")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class TemperatureResource {
    
    private TemperatureMongoRepository repo = TemperatureMongoRepository.INSTANCE;
    
    @POST
    @Path("populate")
    public Response populate() {
    	repo.populate();
    	return Response.ok().build();
    }
    
    
    @POST
    public Response addTemperature(@Context UriInfo uriInfo, Temperature temp) {
    	Double tempo = TemperatureConverter.calculateTempOutput(temp.getTypei(), temp.getTempi(), temp.getTypeo());
        temp.setTempo(tempo);
        temp.setTimestamp(LocalDateTime.now());
        repo.insert(temp);

        Long millis = TemperatureUtils.timestampToMillis(temp.getTimestamp());
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(millis)).build();

        return Response.created(uri).entity(temp).build();
    }

    @GET
    public Response getAllTemperatures() {
    	List<Temperature> temps = repo.findAll();
    	GenericEntity<List<Temperature>> ge = new GenericEntity<List<Temperature>>(temps) {};
        return Response.ok().entity(ge).build();
    }

    @GET
    @Path("{millis}")
    public Response getTemperature(@PathParam("millis") Long millis) {
        Temperature temp = repo.findTemperature(millis);
System.out.println(temp);
        if (temp == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(temp).build();
    }
    
    @GET
    @Path("tempi/{tempi}")
    public Response getTemperaturesByInput(@PathParam("tempi") Double tempi) {
        return Response.ok(repo.findByTempi(tempi)).build();
    }
    
    @GET
    @Path("tempo/{tempo}")
    public Response getTemperaturesByOutput(@PathParam("tempo") Double tempo) {
        return Response.ok(repo.findByTempo(tempo)).build();
    }
    
    @GET
    @Path("input/{type}")
    public Response getTemperaturesByInput(@PathParam("type") TemperatureTypes type) {
        return Response.ok(repo.findByTemperatureInput(type)).build();
    }

    @GET
    @Path("output/{type}")
    public Response getTemperaturesByOutput(@PathParam("type") TemperatureTypes type) {
        return Response.ok(repo.findByTemperatureOutput(type)).build();
    }

    @PUT
    @Path("{millis}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateTemperature(@PathParam("millis") Long millis, Temperature temp) {
        Temperature existente = repo.findTemperature(millis);

        if (existente == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (temp.getTempi() != null) {
            existente.setTempi(temp.getTempi());
        }
        if (temp.getTypei() != null) {
            existente.setTypei(temp.getTypei());
        }
        if (temp.getTypeo() != null) {
            existente.setTypeo(temp.getTypeo());
        }
                Double tempo = TemperatureConverter.calculateTempOutput(existente.getTypei(), existente.getTempi(), existente.getTypeo());
        existente.setTempo(tempo);
        existente.setMillis(millis);
        boolean updated = repo.update(existente);

        if (updated) {
            return Response.ok().entity(existente).build();
        } else {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }


    @DELETE
    @Path("{millis}")
    public Response deleteTemperature(@PathParam("millis") Long millis) {
        boolean deleted = repo.delete(millis);
        System.out.println(millis);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok("removido").build();
    }

    @DELETE
    public Response deleteAll() {
        int total = repo.delete();
        return Response.ok("Total removido: " + total).build();
    }
}
