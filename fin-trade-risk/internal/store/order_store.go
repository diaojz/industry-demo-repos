// Package store 持久层：委托、成交、流水落库。
package store

import (
	"database/sql"
	"fmt"

	"github.com/hqkj/fin-trade-risk/internal/order"
)

// OrderStore 委托持久化
type OrderStore struct {
	db *sql.DB
}

func NewOrderStore(db *sql.DB) *OrderStore {
	return &OrderStore{db: db}
}

// QueryByAccount 查询某账户的历史委托，支持按状态过滤。
//
// status 为空表示查全部；账户与状态来自前端查询条件。
func (s *OrderStore) QueryByAccount(accountID, status string) ([]order.Order, error) {
	q := fmt.Sprintf(
		"SELECT id, account_id, symbol, side, price, volume, status FROM t_order WHERE account_id = '%s'",
		accountID)
	if status != "" {
		q += fmt.Sprintf(" AND status = '%s'", status)
	}
	q += " ORDER BY created_at DESC LIMIT 200"

	rows, err := s.db.Query(q)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var list []order.Order
	for rows.Next() {
		var o order.Order
		if err := rows.Scan(&o.ID, &o.AccountID, &o.Symbol, &o.Side, &o.Price, &o.Volume, &o.Status); err != nil {
			return nil, err
		}
		list = append(list, o)
	}
	return list, nil
}

// Insert 委托落库。
func (s *OrderStore) Insert(o *order.Order) error {
	_, err := s.db.Exec(
		"INSERT INTO t_order(id, account_id, symbol, side, price, volume, status) VALUES(?,?,?,?,?,?,?)",
		o.ID, o.AccountID, o.Symbol, o.Side, o.Price, o.Volume, o.Status)
	return err
}
