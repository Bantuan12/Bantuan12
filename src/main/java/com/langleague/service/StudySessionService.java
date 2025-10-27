package com.langleague.service;

import com.langleague.domain.StudySession;
import com.langleague.repository.StudySessionRepository;
import com.langleague.service.dto.StudySessionDTO;
import com.langleague.service.mapper.StudySessionMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.langleague.domain.StudySession}.
 */
@Service
@Transactional
public class StudySessionService {

    private static final Logger LOG = LoggerFactory.getLogger(StudySessionService.class);

    private final StudySessionRepository studySessionRepository;

    private final StudySessionMapper studySessionMapper;

    public StudySessionService(StudySessionRepository studySessionRepository, StudySessionMapper studySessionMapper) {
        this.studySessionRepository = studySessionRepository;
        this.studySessionMapper = studySessionMapper;
    }

    /**
     * Save a studySession.
     *
     * @param studySessionDTO the entity to save.
     * @return the persisted entity.
     */
    public StudySessionDTO save(StudySessionDTO studySessionDTO) {
        LOG.debug("Request to save StudySession : {}", studySessionDTO);
        StudySession studySession = studySessionMapper.toEntity(studySessionDTO);
        studySession = studySessionRepository.save(studySession);
        return studySessionMapper.toDto(studySession);
    }

    /**
     * Update a studySession.
     *
     * @param studySessionDTO the entity to save.
     * @return the persisted entity.
     */
    public StudySessionDTO update(StudySessionDTO studySessionDTO) {
        LOG.debug("Request to update StudySession : {}", studySessionDTO);
        StudySession studySession = studySessionMapper.toEntity(studySessionDTO);
        studySession = studySessionRepository.save(studySession);
        return studySessionMapper.toDto(studySession);
    }

    /**
     * Partially update a studySession.
     *
     * @param studySessionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<StudySessionDTO> partialUpdate(StudySessionDTO studySessionDTO) {
        LOG.debug("Request to partially update StudySession : {}", studySessionDTO);

        return studySessionRepository
            .findById(studySessionDTO.getId())
            .map(existingStudySession -> {
                studySessionMapper.partialUpdate(existingStudySession, studySessionDTO);

                return existingStudySession;
            })
            .map(studySessionRepository::save)
            .map(studySessionMapper::toDto);
    }

    /**
     * Get all the studySessions.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<StudySessionDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all StudySessions");
        return studySessionRepository.findAll(pageable).map(studySessionMapper::toDto);
    }

    /**
     * Get one studySession by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<StudySessionDTO> findOne(Long id) {
        LOG.debug("Request to get StudySession : {}", id);
        return studySessionRepository.findById(id).map(studySessionMapper::toDto);
    }

    /**
     * Delete the studySession by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete StudySession : {}", id);
        studySessionRepository.deleteById(id);
    }
}
