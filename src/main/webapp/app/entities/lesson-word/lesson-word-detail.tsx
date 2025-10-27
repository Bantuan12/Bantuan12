import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './lesson-word.reducer';

export const LessonWordDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const lessonWordEntity = useAppSelector(state => state.lessonWord.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="lessonWordDetailsHeading">
          <Translate contentKey="langleagueApp.lessonWord.detail.title">LessonWord</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{lessonWordEntity.id}</dd>
          <dt>
            <Translate contentKey="langleagueApp.lessonWord.lesson">Lesson</Translate>
          </dt>
          <dd>{lessonWordEntity.lesson ? lessonWordEntity.lesson.id : ''}</dd>
          <dt>
            <Translate contentKey="langleagueApp.lessonWord.word">Word</Translate>
          </dt>
          <dd>{lessonWordEntity.word ? lessonWordEntity.word.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/lesson-word" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/lesson-word/${lessonWordEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default LessonWordDetail;
