package com.langleague.service;

import com.langleague.domain.UserProgress;
import com.langleague.repository.UserProgressRepository;
import com.langleague.service.dto.UserProgressDTO;
import com.langleague.service.mapper.UserProgressMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.langleague.domain.UserProgress}.
 */
@Service
@Transactional
public class UserProgressService {

    private static final Logger LOG = LoggerFactory.getLogger(UserProgressService.class);

    private final UserProgressRepository userProgressRepository;

    private final UserProgressMapper userProgressMapper;

    public UserProgressService(UserProgressRepository userProgressRepository, UserProgressMapper userProgressMapper) {
        this.userProgressRepository = userProgressRepository;
        this.userProgressMapper = userProgressMapper;
    }

    /**
     * Save a userProgress.
     *
     * @param userProgressDTO the entity to save.
     * @return the persisted entity.
     */
    public UserProgressDTO save(UserProgressDTO userProgressDTO) {
        LOG.debug("Request to save UserProgress : {}", userProgressDTO);
        UserProgress userProgress = userProgressMapper.toEntity(userProgressDTO);
        userProgress = userProgressRepository.save(userProgress);
        return userProgressMapper.toDto(userProgress);
    }

    /**
     * Update a userProgress.
     *
     * @param userProgressDTO the entity to save.
     * @return the persisted entity.
     */
    public UserProgressDTO update(UserProgressDTO userProgressDTO) {
        LOG.debug("Request to update UserProgress : {}", userProgressDTO);
        UserProgress userProgress = userProgressMapper.toEntity(userProgressDTO);
        userProgress = userProgressRepository.save(userProgress);
        return userProgressMapper.toDto(userProgress);
    }

    /**
     * Partially update a userProgress.
     *
     * @param userProgressDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<UserProgressDTO> partialUpdate(UserProgressDTO userProgressDTO) {
        LOG.debug("Request to partially update UserProgress : {}", userProgressDTO);

        return userProgressRepository
            .findById(userProgressDTO.getId())
            .map(existingUserProgress -> {
                userProgressMapper.partialUpdate(existingUserProgress, userProgressDTO);

                return existingUserProgress;
            })
            .map(userProgressRepository::save)
            .map(userProgressMapper::toDto);
    }

    /**
     * Get all the userProgresses.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<UserProgressDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all UserProgresses");
        return userProgressRepository.findAll(pageable).map(userProgressMapper::toDto);
    }

    /**
     * Get one userProgress by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<UserProgressDTO> findOne(Long id) {
        LOG.debug("Request to get UserProgress : {}", id);
        return userProgressRepository.findById(id).map(userProgressMapper::toDto);
    }

    /**
     * Delete the userProgress by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete UserProgress : {}", id);
        userProgressRepository.deleteById(id);
    }
}
