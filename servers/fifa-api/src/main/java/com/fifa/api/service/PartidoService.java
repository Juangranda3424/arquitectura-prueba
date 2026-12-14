package com.fifa.api.service;

import com.fifa.api.dto.AsientoDto;
import com.fifa.api.dto.LocalidadDto;
import com.fifa.api.dto.PartidoDto;
import com.fifa.api.dto.SolicitudPartido;
import com.fifa.api.error.ApiException;
import com.fifa.api.model.Asiento;
import com.fifa.api.model.Localidad;
import com.fifa.api.model.Partido;
import com.fifa.api.repository.PartidoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class PartidoService {

    @Inject
    private PartidoRepository partidos;
    @Inject
    private Calendario calendario;

    public List<PartidoDto> disponibles() {
        return partidos.desde(calendario.hoy()).stream().map(PartidoDto::de).toList();
    }

    public List<LocalidadDto> localidades(String codigo) {
        exigir(codigo);
        return partidos.localidadesDisponibles(codigo, calendario.limiteReserva());
    }

    public List<AsientoDto> asientos(String codigo) {
        exigir(codigo);
        return partidos.asientos(codigo, calendario.limiteReserva());
    }

    public List<AsientoDto> crear(SolicitudPartido solicitud) {
        if (partidos.buscar(solicitud.codigo) != null) {
            throw ApiException.conflicto("PARTIDO_EXISTENTE", "Ya existe un partido con ese código");
        }
        if (solicitud.localidades == null || solicitud.localidades.isEmpty()) {
            throw new ApiException(400, "DATOS_INVALIDOS", "El partido necesita al menos una localidad");
        }
        Partido partido = new Partido();
        partido.setCodigo(solicitud.codigo);
        partido.setEstadioCodigo(solicitud.estadioCodigo);
        copiar(solicitud, partido);
        partidos.guardar(partido);
        partidos.sincronizar();
        int indice = 1;
        for (SolicitudPartido.Localidad l : solicitud.localidades) {
            crearLocalidad(partido.getCodigo(), indice++, l);
        }
        partidos.sincronizar();
        return partidos.asientos(partido.getCodigo(), calendario.limiteReserva());
    }

    private void crearLocalidad(String partido, int indice, SolicitudPartido.Localidad datos) {
        Localidad localidad = new Localidad();
        localidad.setCodigo("L-" + partido + "-" + indice);
        localidad.setPartidoCodigo(partido);
        localidad.setDescripcion(datos.descripcion);
        localidad.setCapacidad(datos.capacidad);
        localidad.setPrecioBase(datos.precio);
        partidos.guardar(localidad);
        partidos.sincronizar();
        for (int f = 0; f < datos.filas; f++) {
            String fila = String.valueOf((char) ('A' + f));
            for (int n = 1; n <= datos.asientosPorFila; n++) {
                Asiento asiento = new Asiento();
                asiento.setCodigo("AS-" + localidad.getCodigo() + "-" + fila + n);
                asiento.setFila(fila);
                asiento.setNumero(n);
                asiento.setEstado("LIBRE");
                asiento.setLocalidadCodigo(localidad.getCodigo());
                partidos.guardar(asiento);
            }
        }
    }

    public PartidoDto actualizar(String codigo, SolicitudPartido solicitud) {
        Partido partido = exigir(codigo);
        if (!partido.getEstadioCodigo().equals(solicitud.estadioCodigo)) {
            throw ApiException.conflicto("ESTADIO_FIJO", "No se puede cambiar el estadio de un partido existente");
        }
        copiar(solicitud, partido);
        return PartidoDto.de(partido);
    }

    public void eliminar(String codigo) {
        Partido partido = exigir(codigo);
        if (partidos.asientosOcupados(codigo, calendario.limiteReserva()) > 0) {
            throw ApiException.conflicto("PARTIDO_CON_VENTAS", "El partido tiene asientos reservados o vendidos");
        }
        partidos.eliminar(partido);
    }

    private static void copiar(SolicitudPartido origen, Partido destino) {
        destino.setEquipoLocal(origen.equipoLocal);
        destino.setEquipoVisitante(origen.equipoVisitante);
        destino.setFechaHora(origen.fechaHora);
    }

    private Partido exigir(String codigo) {
        Partido partido = partidos.buscar(codigo);
        if (partido == null) {
            throw ApiException.noEncontrado("No existe el partido " + codigo);
        }
        return partido;
    }
}
