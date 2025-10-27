import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import WordRelation from './word-relation';
import WordRelationDetail from './word-relation-detail';
import WordRelationUpdate from './word-relation-update';
import WordRelationDeleteDialog from './word-relation-delete-dialog';

const WordRelationRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<WordRelation />} />
    <Route path="new" element={<WordRelationUpdate />} />
    <Route path=":id">
      <Route index element={<WordRelationDetail />} />
      <Route path="edit" element={<WordRelationUpdate />} />
      <Route path="delete" element={<WordRelationDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default WordRelationRoutes;
