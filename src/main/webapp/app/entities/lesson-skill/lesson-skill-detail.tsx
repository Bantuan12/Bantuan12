import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './lesson-skill.reducer';

export const LessonSkillDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const lessonSkillEntity = useAppSelector(state => state.lessonSkill.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="lessonSkillDetailsHeading">
          <Translate contentKey="langleagueApp.lessonSkill.detail.title">LessonSkill</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{lessonSkillEntity.id}</dd>
          <dt>
            <span id="exerciseType">
              <Translate contentKey="langleagueApp.lessonSkill.exerciseType">Exercise Type</Translate>
            </span>
          </dt>
          <dd>{lessonSkillEntity.exerciseType}</dd>
          <dt>
            <span id="has">
              <Translate contentKey="langleagueApp.lessonSkill.has">Has</Translate>
            </span>
          </dt>
          <dd>{lessonSkillEntity.has}</dd>
          <dt>
            <Translate contentKey="langleagueApp.lessonSkill.lesson">Lesson</Translate>
          </dt>
          <dd>{lessonSkillEntity.lesson ? lessonSkillEntity.lesson.id : ''}</dd>
          <dt>
            <Translate contentKey="langleagueApp.lessonSkill.skill">Skill</Translate>
          </dt>
          <dd>{lessonSkillEntity.skill ? lessonSkillEntity.skill.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/lesson-skill" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/lesson-skill/${lessonSkillEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default LessonSkillDetail;
