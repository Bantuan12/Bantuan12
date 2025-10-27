import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getLessonSkills } from 'app/entities/lesson-skill/lesson-skill.reducer';
import { createEntity, getEntity, reset, updateEntity } from './listening-exercise.reducer';

export const ListeningExerciseUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const lessonSkills = useAppSelector(state => state.lessonSkill.entities);
  const listeningExerciseEntity = useAppSelector(state => state.listeningExercise.entity);
  const loading = useAppSelector(state => state.listeningExercise.loading);
  const updating = useAppSelector(state => state.listeningExercise.updating);
  const updateSuccess = useAppSelector(state => state.listeningExercise.updateSuccess);

  const handleClose = () => {
    navigate(`/listening-exercise${location.search}`);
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
    if (values.chart !== undefined && typeof values.chart !== 'number') {
      values.chart = Number(values.chart);
    }

    const entity = {
      ...listeningExerciseEntity,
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
          ...listeningExerciseEntity,
          lessonSkill: listeningExerciseEntity?.lessonSkill?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.listeningExercise.home.createOrEditLabel" data-cy="ListeningExerciseCreateUpdateHeading">
            <Translate contentKey="langleagueApp.listeningExercise.home.createOrEditLabel">Create or edit a ListeningExercise</Translate>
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
                  id="listening-exercise-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.audioPath')}
                id="listening-exercise-audioPath"
                name="audioPath"
                data-cy="audioPath"
                type="text"
                validate={{
                  maxLength: { value: 512, message: translate('entity.validation.maxlength', { max: 512 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.transcript')}
                id="listening-exercise-transcript"
                name="transcript"
                data-cy="transcript"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.question')}
                id="listening-exercise-question"
                name="question"
                data-cy="question"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.optionA')}
                id="listening-exercise-optionA"
                name="optionA"
                data-cy="optionA"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.optionB')}
                id="listening-exercise-optionB"
                name="optionB"
                data-cy="optionB"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.optionC')}
                id="listening-exercise-optionC"
                name="optionC"
                data-cy="optionC"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.correctOption')}
                id="listening-exercise-correctOption"
                name="correctOption"
                data-cy="correctOption"
                type="text"
                validate={{
                  maxLength: { value: 255, message: translate('entity.validation.maxlength', { max: 255 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.listeningExercise.chart')}
                id="listening-exercise-chart"
                name="chart"
                data-cy="chart"
                type="text"
              />
              <ValidatedField
                id="listening-exercise-lessonSkill"
                name="lessonSkill"
                data-cy="lessonSkill"
                label={translate('langleagueApp.listeningExercise.lessonSkill')}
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
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/listening-exercise" replace color="info">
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

export default ListeningExerciseUpdate;
