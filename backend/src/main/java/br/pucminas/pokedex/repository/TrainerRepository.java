package br.pucminas.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import br.pucminas.pokedex.model.Trainer;

/** Acesso à coleção {@code trainers}. */
public interface TrainerRepository extends MongoRepository<Trainer, Integer> {
}
