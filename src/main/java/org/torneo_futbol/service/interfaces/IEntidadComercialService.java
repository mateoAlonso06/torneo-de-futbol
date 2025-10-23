package org.torneo_futbol.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.torneo_futbol.dtos.request.EntidadComercialRequestDTO;
import org.torneo_futbol.dtos.response.EntidadComercialResponseDTO;

public interface IEntidadComercialService {
    EntidadComercialResponseDTO createEntidadComercial(EntidadComercialRequestDTO entidadComercialDTO);

    EntidadComercialResponseDTO getEntidadComercialById(Integer idEntidadComercial);

    Page<EntidadComercialResponseDTO> getAllEntidadesComerciales(Pageable pageable);

    EntidadComercialResponseDTO addEQuipoToEntidadComercial(Integer idEntidadComercial, Integer idEquipo);

    void removeEquipoFromEntidadComercial(Integer idEntidadComercial, Integer idEquipo);

    void deleteEntidadComercialById(Integer idEntidadComercial);
}
