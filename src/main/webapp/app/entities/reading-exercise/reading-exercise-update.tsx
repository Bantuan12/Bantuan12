import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getLessonSkills } from 'app/entities/lesson-skill/lesson-skill.reducer';
import { createEntity, getEntity, reset, updateEntity } from './reading-exercise.reducer';

export const ReadingExerciseUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const lessonSkills = useAppSelector(state => state.lessonSkill.entities);
  const readingExerciseEntity = useAppSelector(state => state.readingExercise.entity);
  const loading = useAppSelector(state => state.readingExercise.loading);
  const updating = useAppSelector(state => state.readingExercise.updating);
  const updateSuccess = useAppSelector(state => state.readingExercise.updateSuccess);

  const handleClose = () => {
    navigate(`/reading-exercise${location.search}`);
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
      ...readingExerciseEntity,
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
          ...readingExerciseEntity,
          lessonSkill: readingExerciseEntity?.lessonSkill?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.readingExercise.home.createOrEditLabel" data-cy="ReadingExerciseCreateUpdateHeading">
            <Translate contentKey="langleagueApp.readingExercise.home.createOrEditLabel">Create or edit a ReadingExercise</Translate>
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
                  id="reading-exercise-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.readingExercise.passage')}
                id="reading-exercise-passage"
                name="passage"
                data-cy="passage"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.readingExercise.question')}
                id="reading-exercise-question"
                name="question"
                data-cy="question"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.readingExercise.options')}
                id="reading-exercise-options"
                name="options"
                data-cy="options"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.readingExercise.correctAnswer')}
                id="reading-exercise-correctAnswer"
                name="correctAnswer"
                data-cy="correctAnswer"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                id="reading-exercise-lessonSkill"
                name="lessonSkill"
                data-cy="lessonSkill"
                label={translate('langleagueApp.readingExercise.lessonSkill')}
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
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/reading-exercise" replace color="info">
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

export default ReadingExerciseUpdate;
