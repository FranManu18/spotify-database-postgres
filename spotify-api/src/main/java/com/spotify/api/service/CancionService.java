package com.spotify.api.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spotify.api.exception.ResourceNotFoundException;
import com.spotify.api.model.Artista;
import com.spotify.api.model.Cancion;
import com.spotify.api.model.CancionId;
import com.spotify.api.repository.ArtistaRepository;
import com.spotify.api.repository.CancionRepository;


@Service
public class CancionService {
	@Autowired
    private CancionRepository repo;

	@Autowired
	private ArtistaRepository artistaRepo;
	
	
	private void chequearClaves(CancionId id) {
		 if(!repo.existsById(id)) {
			 throw new ResourceNotFoundException("La cancion con el id de artista "+id.getIdArtista()+" y el nombre "+id.getNombre()+" no existe");
		 }
	}
	
	public List<Cancion> listarTodas(){
		return repo.findAll();
	}
	
	public Cancion guardar(Cancion cancion) {
		return repo.save(cancion);
	}
	
	 public Cancion actualizar(Integer idArtista,String nombre,Cancion cancionNueva) {
		 CancionId id=new CancionId(idArtista,nombre);
		 chequearClaves(id);
		 Cancion cancion=repo.findById(id).orElse(null);
		 cancion.setReproducciones(cancionNueva.getReproducciones());
		 cancion.setDuracion(cancionNueva.getDuracion());
		 cancion.setPortada(cancionNueva.getPortada());
		 return repo.save(cancion);
	 }
	    
	 @Transactional
	 public void eliminarPorId(Integer idArtista,String nombre) {
		 CancionId id=new CancionId(idArtista,nombre);
		 chequearClaves(id);

		 Artista artista = artistaRepo.findById(idArtista).orElse(null);
		 if (artista != null && nombre.equals(artista.getCancionMasEscuchada())) {
			 artista.setCancionMasEscuchada(null);
			 artistaRepo.save(artista);
		 }

		 repo.deleteById(id);
	 }
	    
	 public List<Cancion> buscarPorNombreParcial(String palabra) {
		 return repo.findByNombreContainingIgnoreCaseOrderByReproduccionesDesc(palabra);
	 }
	    
	 public List<Cancion>cancionesMasReproducidas(Integer numero){
		 return repo.findByReproduccionesGreaterThan(numero);
	 }
	 
	 public Cancion buscarPorId(Integer idArtista,String nombre) {
		 CancionId id=new CancionId(idArtista,nombre);
		 chequearClaves(id);
		 return repo.findById(id).orElse(null);
	 }
	 
	 public Page<Cancion> listarConPaginacion(int pagina, int cantidad, String ordenarPor) {
	        Pageable paginacion = PageRequest.of(pagina, cantidad, Sort.by(ordenarPor).ascending());
	        return repo.findAll(paginacion);
	    }
}
