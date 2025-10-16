package br.edu.ifpr.tempconv.restful;

import java.net.URI;
import java.time.LocalDateTime;

import br.edu.ifpr.tempconv.model.Temperature;
import br.edu.ifpr.tempconv.model.types.TemperatureTypes;
import br.edu.ifpr.tempconv.repository.TemperatureRepository;
import br.edu.ifpr.tempconv.utils.TemperatureConverter;
import br.edu.ifpr.tempconv.utils.TemperatureUtils;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;

@Path("temperatures")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class TemperatureConverterResource {
	private TemperatureRepository repo = TemperatureRepository.INSTANCE;
	
	@GET @Path("temppp/{ti}/{tiv:[-+]?\\d*([.,]\\d+)?}/{to}")
	public Response temppp(@PathParam("ti") TemperatureTypes ti,
				              @PathParam("tiv") String tiv,
				              @PathParam("to") TemperatureTypes to) {
		return processTemperature(ti,tiv,to);
	}

	@GET @Path("tempqp")
	public Response tempqp(@QueryParam("ti") TemperatureTypes ti,
				              @QueryParam("tiv") String tiv,
				              @QueryParam("to") TemperatureTypes to) {

		if (tiv == null || !tiv.matches("^[-+]?\\d*([.,]\\d+)?$"))
			return Response.status(Status.BAD_REQUEST) // 400
						      .entity("Temperatura inválida.")
			               .header("Content-Type",MediaType.TEXT_PLAIN +
                                 ";charset=utf-8")
						      .build();


		return processTemperature(ti,tiv,to);
	}
	
	@POST @Path("form1")
	public Response formParam(@Context UriInfo uriInfo,
				             @BeanParam Temperature temp) {
		
		Double tempo = TemperatureConverter.calculateTempOutput(temp.getTypei(), temp.getTempi(), temp.getTypeo());
		
		Temperature temperature = new Temperature(temp.getTempi(), temp.getTypei(), tempo, temp.getTypeo());
		
		repo.insert(temperature);
		
		//O objeto acima poderia ser criado usando o construtor default, mas da forma que foi criado, serve para
		//armazenar para a posteridade
		Long millis = TemperatureUtils.timestampToMillis(temp.getTimestamp());
		
		//URL de retorno
		//http://localhost:8080/tempconv/webapi/temperatures/99999999(millis)
		UriBuilder builder = uriInfo.getBaseUriBuilder();
		URI uri = builder.path("temperatures").path(String.valueOf(millis)).build();
		
		//return Response.created(uri).build(); //STATUS 201
		return Response.ok(temperature).location(uri).build(); //STATUS 200
	}

	

	
	private Response processTemperature(TemperatureTypes ti, String tiv, TemperatureTypes to) {
	   String str   = tiv.replace(',','.');
	   Double tempi = Double.valueOf(str);
	   Double tempo = TemperatureConverter.calculateTempOutput(ti,tempi,to);

	   Temperature temp  = new Temperature(tempi,ti,tempo,to);

      return Response.ok()
		               .entity(temp)
		               //.header("Content-Type",MediaType.TEXT_PLAIN +
		               //                       ";charset=utf-8")
		               .build();
	}
	
	

//	   String str   = tiv.replace(',','.');
//	   Double tempi = Double.valueOf(str);
//	   Double tempo = TemperatureConverter.calculateTempOutput(ti,tempi,to);
//
//	   Temperature temp  = new Temperature(tempi,ti,tempo,to);
//
//   return Response.ok()
//		               .entity(temp.toString())
//		               .header("Content-Type",MediaType.TEXT_PLAIN +
//		                                      ";charset=utf-8")
//		               .build();
}


