import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getLessons } from 'app/entities/lesson/lesson.reducer';
import { getEntities as getSkills } from 'app/entities/skill/skill.reducer';
import { createEntity, getEntity, reset, updateEntity } from './lesson-skill.reducer';

export const LessonSkillUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const lessons = useAppSelector(state => state.lesson.entities);
  const skills = useAppSelector(state => state.skill.entities);
  const lessonSkillEntity = useAppSelector(state => state.lessonSkill.entity);
  const loading = useAppSelector(state => state.lessonSkill.loading);
  const updating = useAppSelector(state => state.lessonSkill.updating);
  const updateSuccess = useAppSelector(state => state.lessonSkill.updateSuccess);

  const handleClose = () => {
    navigate(`/lesson-skill${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getLessons({}));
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

    const entity = {
      ...lessonSkillEntity,
      ...values,
      lesson: lessons.find(it => it.id.toString() === values.lesson?.toString()),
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
      ? {}
      : {
          ...lessonSkillEntity,
          lesson: lessonSkillEntity?.lesson?.id,
          skill: lessonSkillEntity?.skill?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.lessonSkill.home.createOrEditLabel" data-cy="LessonSkillCreateUpdateHeading">
            <Translate contentKey="langleagueApp.lessonSkill.home.createOrEditLabel">Create or edit a LessonSkill</Translate>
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
                  id="lesson-skill-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('langleagueApp.lessonSkill.exerciseType')}
                id="lesson-skill-exerciseType"
                name="exerciseType"
                data-cy="exerciseType"
                type="text"
                validate={{
                  maxLength: { value: 50, message: translate('entity.validation.maxlength', { max: 50 }) },
                }}
              />
              <ValidatedField
                label={translate('langleagueApp.lessonSkill.has')}
                id="lesson-skill-has"
                name="has"
                data-cy="has"
                type="textarea"
              />
              <ValidatedField
                id="lesson-skill-lesson"
                name="lesson"
                data-cy="lesson"
                label={translate('langleagueApp.lessonSkill.lesson')}
                type="select"
              >
                <option value="" key="0" />
                {lessons
                  ? lessons.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <ValidatedField
                id="lesson-skill-skill"
                name="skill"
                data-cy="skill"
                label={translate('langleagueApp.lessonSkill.skill')}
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
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/lesson-skill" replace color="info">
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

export default LessonSkillUpdate;
