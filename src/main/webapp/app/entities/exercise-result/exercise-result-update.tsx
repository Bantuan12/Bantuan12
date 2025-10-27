import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getAppUsers } from 'app/entities/app-user/app-user.reducer';
import { getEntities as getSkills } from 'app/entities/skill/skill.reducer';
import { createEntity, getEntity, reset, updateEntity } from './exercise-result.reducer';

export const ExerciseResultUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const appUsers = useAppSelector(state => state.appUser.entities);
  const skills = useAppSelector(state => state.skill.entities);
  const exerciseResultEntity = useAppSelector(state => state.exerciseResult.entity);
  const loading = useAppSelector(state => state.exerciseResult.loading);
  const updating = useAppSelector(state => state.exerciseResult.updating);
  const updateSuccess = useAppSelector(state => state.exerciseResult.updateSuccess);

  const handleClose = () => {
    navigate(`/exercise-result${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getAppUsers({}));
    dispatch(getSkills({}));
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
    if (values.score !== undefined && typeof values.score !== 'number') {
      values.score = Number(values.score);
    }
    values.submittedAt = convertDateTimeToServer(values.submittedAt);

    const entity = {
      ...exerciseResultEntity,
      ...values,
      appUser: appUsers.find(it => it.id.toString() === values.appUser?.toString()),
      skill: skills.find(it => it.id.toString() === values.skill?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {
          submittedAt: displayDefaultDateTime(),
        }
      : {
          ...exerciseResultEntity,
          submittedAt: convertDateTimeFromServer(exerciseResultEntity.submittedAt),
          appUser: exerciseResultEntity?.appUser?.id,
          skill: exerciseResultEntity?.skill?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.exerciseResult.home.createOrEditLabel" data-cy="ExerciseResultCreateUpdateHeading">
            <Translate contentKey="langleagueApp.exerciseResult.home.createOrEditLabel">Create or edit a ExerciseResult</Translate>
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
                  id="exercise-result-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.exerciseResult.exerciseType')}
                id="exercise-result-exerciseType"
                name="exerciseType"
                data-cy="exerciseType"
                type="text"
                validate={{
                  maxLength: { value: 50, message: translate('entity.validation.maxlength', { max: 50 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.exerciseResult.score')}
                id="exercise-result-score"
                name="score"
                data-cy="score"
                type="text"
              />
              <ValidatedField
                label={translate('langleagueApp.exerciseResult.answer')}
                id="exercise-result-answer"
                name="answer"
                data-cy="answer"
                type="textarea"
              />
              <ValidatedField
                label={translate('langleagueApp.exerciseResult.audioPath')}
                id="exercise-result-audioPath"
                name="audioPath"
                data-cy="audioPath"
                type="text"
                validate={{
                  maxLength: { value: 512, message: translate('entity.validation.maxlength', { max: 512 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.exerciseResult.submittedAt')}
                id="exercise-result-submittedAt"
                name="submittedAt"
                data-cy="submittedAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                id="exercise-result-appUser"
                name="appUser"
                data-cy="appUser"
                label={translate('langleagueApp.exerciseResult.appUser')}
                type="select"
              >
                <option value="" key="0" />
                {appUsers
                  ? appUsers.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                id="exercise-result-skill"
                name="skill"
                data-cy="skill"
                label={translate('langleagueApp.exerciseResult.skill')}
                type="select"
              >
                <option value="" key="0" />
                {skills
                  ? skills.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/exercise-result" replace color="info">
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

export default ExerciseResultUpdate;
