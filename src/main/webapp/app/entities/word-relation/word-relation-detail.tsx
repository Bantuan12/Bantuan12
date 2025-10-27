import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './word-relation.reducer';

export const WordRelationDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const wordRelationEntity = useAppSelector(state => state.wordRelation.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="wordRelationDetailsHeading">
          <Translate contentKey="langleagueApp.wordRelation.detail.title">WordRelation</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{wordRelationEntity.id}</dd>
          <dt>
            <span id="relationType">
              <Translate contentKey="langleagueApp.wordRelation.relationType">Relation Type</Translate>
            </span>
          </dt>
          <dd>{wordRelationEntity.relationType}</dd>
          <dt>
            <span id="description">
              <Translate contentKey="langleagueApp.wordRelation.description">Description</Translate>
            </span>
          </dt>
          <dd>{wordRelationEntity.description}</dd>
        </dl>
        <Button tag={Link} to="/word-relation" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/word-relation/${wordRelationEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default WordRelationDetail;
