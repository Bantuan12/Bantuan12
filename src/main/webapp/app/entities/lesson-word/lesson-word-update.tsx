import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getLessons } from 'app/entities/lesson/lesson.reducer';
import { getEntities as getWords } from 'app/entities/word/word.reducer';
import { createEntity, getEntity, reset, updateEntity } from './lesson-word.reducer';

export const LessonWordUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const lessons = useAppSelector(state => state.lesson.entities);
  const words = useAppSelector(state => state.word.entities);
  const lessonWordEntity = useAppSelector(state => state.lessonWord.entity);
  const loading = useAppSelector(state => state.lessonWord.loading);
  const updating = useAppSelector(state => state.lessonWord.updating);
  const updateSuccess = useAppSelector(state => state.lessonWord.updateSuccess);

  const handleClose = () => {
    navigate(`/lesson-word${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getLessons({}));
    dispatch(getWords({}));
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
      ...lessonWordEntity,
      ...values,
      lesson: lessons.find(it => it.id.toString() === values.lesson?.toString()),
      word: words.find(it => it.id.toString() === values.word?.toString()),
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
          ...lessonWordEntity,
          lesson: lessonWordEntity?.lesson?.id,
          word: lessonWordEntity?.word?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="langleagueApp.lessonWord.home.createOrEditLabel" data-cy="LessonWordCreateUpdateHeading">
            <Translate contentKey="langleagueApp.lessonWord.home.createOrEditLabel">Create or edit a LessonWord</Translate>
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
                  id="lesson-word-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                id="lesson-word-lesson"
                name="lesson"
                data-cy="lesson"
                label={translate('langleagueApp.lessonWord.lesson')}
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
                id="lesson-word-word"
                name="word"
                data-cy="word"
                label={translate('langleagueApp.lessonWord.word')}
                type="select"
              >
                <option value="" key="0" />
                {words
                  ? words.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.id}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/lesson-word" replace color="info">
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

export default LessonWordUpdate;
