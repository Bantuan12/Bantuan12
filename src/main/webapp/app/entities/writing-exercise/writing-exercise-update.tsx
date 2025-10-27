import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getLessonSkills } from 'app/entities/lesson-skill/lesson-skill.reducer';
import { createEntity, getEntity, reset, updateEntity } from './writing-exercise.reducer';

export const WritingExerciseUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const lessonSkills = useAppSelector(state => state.lessonSkill.entities);
  const writingExerciseEntity = useAppSelector(state => state.writingExercise.entity);
  const loading = useAppSelector(state => state.writingExercise.loading);
  const updating = useAppSelector(state => state.writingExercise.updating);
  const updateSuccess = useAppSelector(state => state.writingExercise.updateSuccess);

  const handleClose = () => {
    navigate(`/writing-exercise${location.search}`);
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
    if (values.maxLength !== undefined && typeof values.maxLength !== 'number') {
      values.maxLength = Number(values.maxLength);
    }

    const entity = {
      ...writingExerciseEntity,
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
          ...writingExerciseEntity,
          lessonSkill: writingExerciseEntity?.lessonSkill?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.writingExercise.home.createOrEditLabel" data-cy="WritingExerciseCreateUpdateHeading">
            <Translate contentKey="langleagueApp.writingExercise.home.createOrEditLabel">Create or edit a WritingExercise</Translate>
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
                  id="writing-exercise-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.writingExercise.prompt')}
                id="writing-exercise-prompt"
                name="prompt"
                data-cy="prompt"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.writingExercise.wordLimit')}
                id="writing-exercise-wordLimit"
                name="wordLimit"
                data-cy="wordLimit"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.writingExercise.maxLength')}
                id="writing-exercise-maxLength"
                name="maxLength"
                data-cy="maxLength"
                type="text"
              />
              <ValidatedField
                label={translate('langleagueApp.writingExercise.sampleAnswer')}
                id="writing-exercise-sampleAnswer"
                name="sampleAnswer"
                data-cy="sampleAnswer"
                type="textarea"
              />
              <ValidatedField
                id="writing-exercise-lessonSkill"
                name="lessonSkill"
                data-cy="lessonSkill"
                label={translate('langleagueApp.writingExercise.lessonSkill')}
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
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/writing-exercise" replace color="info">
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

export default WritingExerciseUpdate;
