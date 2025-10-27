import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getLessonSkills } from 'app/entities/lesson-skill/lesson-skill.reducer';
import { createEntity, getEntity, reset, updateEntity } from './speaking-exercise.reducer';

export const SpeakingExerciseUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const lessonSkills = useAppSelector(state => state.lessonSkill.entities);
  const speakingExerciseEntity = useAppSelector(state => state.speakingExercise.entity);
  const loading = useAppSelector(state => state.speakingExercise.loading);
  const updating = useAppSelector(state => state.speakingExercise.updating);
  const updateSuccess = useAppSelector(state => state.speakingExercise.updateSuccess);

  const handleClose = () => {
    navigate(`/speaking-exercise${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getLessonSkills({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }

    const entity = {
      ...speakingExerciseEntity,
      ...values,
      lessonSkill: lessonSkills.find(it => it.id.toString() === values.lessonSkill?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {}
      : {
          ...speakingExerciseEntity,
          lessonSkill: speakingExerciseEntity?.lessonSkill?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.speakingExercise.home.createOrEditLabel" data-cy="SpeakingExerciseCreateUpdateHeading">
            <Translate contentKey="langleagueApp.speakingExercise.home.createOrEditLabel">Create or edit a SpeakingExercise</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="speaking-exercise-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.speakingExercise.prompt')}
                id="speaking-exercise-prompt"
                name="prompt"
                data-cy="prompt"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.speakingExercise.sampleAudio')}
                id="speaking-exercise-sampleAudio"
                name="sampleAudio"
                data-cy="sampleAudio"
                type="text"
                validate={{
                  maxLength: { value: 512, message: translate('entity.validation.maxlength', { max: 512 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.speakingExercise.targetPhrase')}
                id="speaking-exercise-targetPhrase"
                name="targetPhrase"
                data-cy="targetPhrase"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.speakingExercise.evaluationMethod')}
                id="speaking-exercise-evaluationMethod"
                name="evaluationMethod"
                data-cy="evaluationMethod"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                id="speaking-exercise-lessonSkill"
                name="lessonSkill"
                data-cy="lessonSkill"
                label={translate('langleagueApp.speakingExercise.lessonSkill')}
                type="select"
              >
                <option value="" key="0" />
                {lessonSkills
                  ? lessonSkills.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/speaking-exercise" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default SpeakingExerciseUpdate;
