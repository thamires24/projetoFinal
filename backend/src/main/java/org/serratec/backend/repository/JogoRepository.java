package org.serratec.backend.repository;

import java.util.List;
import java.util.Optional;

import org.serratec.backend.entity.Jogo;
import org.serratec.backend.enums.JogoStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JogoRepository extends JpaRepository<Jogo, Long> {
	@Query("SELECT j.id FROM Jogo j WHERE j.status = :status")
    List<Long> findIdsByStatus(JogoStatus status);
	
	@Query("SELECT j FROM Jogo j LEFT JOIN FETCH j.pedidos WHERE j.id = :id")
    Optional<Jogo> findJogoWithPedidosById(@Param("id") Long id);
}