package com.ticketpremium.api.service;

import com.ticketpremium.api.client.FifaClient;
import com.ticketpremium.api.dto.SolicitudPartido;
import com.ticketpremium.api.error.ApiException;
import com.ticketpremium.api.model.Asiento;
import com.ticketpremium.api.model.Estadio;
import com.ticketpremium.api.model.Localidad;
import com.ticketpremium.api.model.Partido;
import com.ticketpremium.api.repository.Datos;
import com.ticketpremium.api.repository.FacturaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** FIFA owns the matches: every change is made locally and in FIFA, or in neither. */
@ApplicationScoped
@Transactional
public class PartidoService {

    @Inject
    private Datos datos;
    @Inject
    private FacturaRepository facturas;
    @Inject
    private FifaClient fifa;

    /** Matches on sale according to FIFA, with the stadium data of the store. */
    public JsonArray catalogo() {
        Map<String, Estadio> estadios = datos.listar(Estadio.class, "codigo").stream()
                .collect(Collectors.toMap(Estadio::getCodigo, Function.identity()));
        var lista = Json.createArrayBuilder();
        for (JsonObject p : fifa.partidosDisponibles().getValuesAs(JsonObject.class)) {
            var partido = Json.createObjectBuilder(p);
            Estadio e = estadios.get(p.getString("estadioCodigo"));
            if (e != null) {
                partido.add("estadio", e.getNombre()).add("ciudad", e.getCiudad() == null ? "" : e.getCiudad());
            }
            lista.add(partido);
        }
        return lista.build();
    }

    public List<Partido> listar() {
        return datos.listar(Partido.class, "codigo");
    }

    public Partido consultar(String codigo) {
        return datos.exigir(Partido.class, codigo);
    }

    public Partido crear(SolicitudPartido solicitud) {
        datos.exigir(Estadio.class, solicitud.estadioCodigo);
        List<Localidad> localidades = datos.listar(Localidad.class, "estadioCodigo", solicitud.estadioCodigo, "codigo");
        if (localidades.isEmpty() || localidades.size() > 9) {
            throw ApiException.conflicto("ESTADIO_SIN_LOCALIDADES", "El estadio debe tener entre 1 y 9 localidades");
        }
        Partido partido = new Partido();
        partido.setCodigo(solicitud.codigo);
        partido.setEstadioCodigo(solicitud.estadioCodigo);
        copiar(solicitud, partido);
        datos.crear(partido, partido.getCodigo());
        JsonArray asientos = fifa.crearPartido(solicitud, localidades);
        try {
            for (JsonValue v : asientos) {
                crearAsiento(v.asJsonObject(), partido.getCodigo(), localidades);
            }
        } catch (RuntimeException e) {
            fifa.eliminarPartido(partido.getCodigo());
            throw e;
        }
        return partido;
    }

    private void crearAsiento(JsonObject datosFifa, String partido, List<Localidad> localidades) {
        String localidad = datosFifa.getString("localidadCodigo");
        int indice = Integer.parseInt(localidad.substring(localidad.lastIndexOf('-') + 1));
        Asiento asiento = new Asiento();
        asiento.setCodigo(datosFifa.getString("codigo"));
        asiento.setFila(datosFifa.getString("fila"));
        asiento.setNumero(datosFifa.getInt("numero"));
        asiento.setEstado("LIBRE");
        asiento.setPartidoCodigo(partido);
        asiento.setLocalidadCodigo(localidades.get(indice - 1).getCodigo());
        datos.crear(asiento, asiento.getCodigo());
    }

    public Partido actualizar(String codigo, SolicitudPartido solicitud) {
        Partido partido = datos.exigir(Partido.class, codigo);
        solicitud.codigo = codigo;
        copiar(solicitud, partido);
        Partido guardado = datos.actualizar(partido);
        fifa.actualizarPartido(solicitud);
        return guardado;
    }

    public void eliminar(String codigo) {
        Partido partido = datos.exigir(Partido.class, codigo);
        if (facturas.ventasDelPartido(codigo) > 0) {
            throw ApiException.conflicto("PARTIDO_CON_VENTAS", "El partido tiene facturas registradas");
        }
        datos.eliminarDonde(Asiento.class, "partidoCodigo", codigo);
        datos.eliminar(partido);
        fifa.eliminarPartido(codigo);
    }

    private static void copiar(SolicitudPartido origen, Partido destino) {
        destino.setEquipoLocal(origen.equipoLocal);
        destino.setEquipoVisitante(origen.equipoVisitante);
        destino.setFechaHora(origen.fechaHora);
    }
}
