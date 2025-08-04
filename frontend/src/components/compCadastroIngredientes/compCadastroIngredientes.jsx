import React, { useState, useEffect } from 'react';
import PropTypes from 'prop-types';
import { lighten } from '@mui/system';
import { Table, TableBody, TableCell, TableContainer, TableHead, TablePagination, TableRow, TableSortLabel, Toolbar, Typography, Paper, Checkbox, IconButton, Tooltip, FormControlLabel, Switch } from '@mui/material';
import DeleteIcon from '@mui/icons-material/Delete';
import FilterListIcon from '@mui/icons-material/FilterList';
import CadastroIngrediente from '../CadastroIngredientes/CadastroIngredientes'
import { BotaoAdicionar } from '../Button/ButtonPadrao';
import styles from './CompCadastroIngredientes.module.css';
import { useEstoqueIngrediente } from '../../hooks/useEstoqueIngrediente';

function descendingComparator(a, b, orderBy) {
  if (b[orderBy] < a[orderBy]) return -1;
  if (b[orderBy] > a[orderBy]) return 1;
  return 0;
}

function getComparator(order, orderBy) {
  return order === 'desc' ? (a, b) => descendingComparator(a, b, orderBy) : (a, b) => -descendingComparator(a, b, orderBy);
}

function stableSort(array, comparator) {
  const stabilizedThis = array.map((el, index) => [el, index]);
  stabilizedThis.sort((a, b) => {
    const order = comparator(a[0], b[0]);
    if (order !== 0) return order;
    return a[1] - b[1];
  });
  return stabilizedThis.map((el) => el[0]);
}

const headCells = [
  { id: 'nome', numeric: false, disablePadding: true, label: 'Ingrediente' },
  { id: 'unidade', numeric: false, disablePadding: false, label: 'Unidade' },
  { id: 'estoqueAtual', numeric: true, disablePadding: false, label: 'Estoque Atual' },
  { id: 'estoqueMinimo', numeric: true, disablePadding: false, label: 'Estoque Mínimo' },
  { id: 'estoqueMaximo', numeric: true, disablePadding: false, label: 'Estoque Máximo' },
  { id: 'leadTime', numeric: true, disablePadding: false, label: 'Lead Time (dias)' },
  { id: 'pontoPedido', numeric: true, disablePadding: false, label: 'Ponto Segurança' },
];

function EnhancedTableHead(props) {
  const { onSelectAllClick, order, orderBy, numSelected, rowCount, onRequestSort } = props;
  const createSortHandler = (property) => (event) => onRequestSort(event, property);

  return (
    <TableHead id="topo" style={{ backgroundColor: '#FF9E42', fontPalette: 'secondary' }}>
      <TableRow>
        <TableCell padding="checkbox">
          <Checkbox indeterminate={numSelected > 0 && numSelected < rowCount} checked={rowCount > 0 && numSelected === rowCount} onChange={onSelectAllClick} inputProps={{ 'aria-label': 'select all' }} />
        </TableCell>
        {headCells.map((headCell) => (
          <TableCell key={headCell.id} align={headCell.numeric ? 'right' : 'left'} padding={headCell.disablePadding ? 'none' : 'normal'} sortDirection={orderBy === headCell.id ? order : false}>
            <TableSortLabel active={orderBy === headCell.id} direction={orderBy === headCell.id ? order : 'asc'} onClick={createSortHandler(headCell.id)}>
              {headCell.label}
              {orderBy === headCell.id ? (
                <span
                  style={{
                    border: 0,
                    clip: 'rect(0 0 0 0)',
                    height: 1,
                    margin: -1,
                    overflow: 'hidden',
                    padding: 0,
                    position: 'absolute',
                    top: 20,
                    width: 1,
                    color: '#FFF4E6',
                    fontFamily: 'Atkinson Hyperlegible',
                  }}>
                  {order === 'desc' ? 'sorted descending' : 'sorted ascending'}
                </span>
              ) : null}
            </TableSortLabel>
          </TableCell>
        ))}
      </TableRow>
    </TableHead>
  );
}

EnhancedTableHead.propTypes = {
  numSelected: PropTypes.number.isRequired,
  onRequestSort: PropTypes.func.isRequired,
  onSelectAllClick: PropTypes.func.isRequired,
  order: PropTypes.oneOf(['asc', 'desc']).isRequired,
  orderBy: PropTypes.string.isRequired,
  rowCount: PropTypes.number.isRequired,
};

const EnhancedTableToolbar = ({ numSelected }) => (
  <Toolbar
    sx={(theme) => ({
      pl: 2,
      pr: 1,
      ...(numSelected > 0 && {
        color: theme.palette.secondary.main,
        backgroundColor: lighten(theme.palette.primary.main, 0.85),
      }),
    })}>
    {numSelected > 0 ? (
      <Typography sx={{ flex: '1 1 100%' }} color="inherit" variant="subtitle1" component="div">
        {numSelected} selecionado(s)
      </Typography>
    ) : (
      <Typography sx={{ flex: '1 1 100%' }} variant="h6" id="tableTitle" component="div">
        Cadastro de Ingredientes
      </Typography>
    )}
    {numSelected > 0 ? (
      <Tooltip title="Deletar">
        <IconButton aria-label="delete">
          <DeleteIcon />
        </IconButton>
      </Tooltip>
    ) : (
      <Tooltip title="Filtrar lista">
        <IconButton aria-label="filter list">
          <FilterListIcon />
        </IconButton>
      </Tooltip>
    )}
  </Toolbar>
);

EnhancedTableToolbar.propTypes = {
  numSelected: PropTypes.number.isRequired,
};

export default function ModuloCadastroIngrediente() {
  const { dados, loading } = useEstoqueIngrediente();
  
  useEffect(() => {
  if (!loading && dados.length > 0) {
    localStorage.setItem('ingredientesEstoque', JSON.stringify(dados));
  }
}, [dados, loading]);


  const [rowsPerPage, setRowsPerPage] = useState(5);
  const [page, setPage] = useState(0);

  const [order, setOrder] = useState('asc');
  const [orderBy, setOrderBy] = useState('nome');

  const [dense, setDense] = useState(false);

  const [selected, setSelected] = useState([]);

  const [modalIngredienteAberto, setModalIngredienteAberto] = useState(false);
  const abrirModalIngrediente = () => setModalIngredienteAberto(true);
  const fecharModalIngrediente = () => setModalIngredienteAberto(false);

  const rows = dados.map((item) => ({
    nome: item.nome,
    unidade: item.unidade,
    estoqueAtual: item.estoqueAtual ?? 0,
    estoqueMinimo: item.estoqueMinimo ?? 0,
    estoqueMaximo: item.estoqueMax ?? 0,
    leadTime: item.leadTime ?? 0,
    pontoPedido: item.pontoPedido ?? 0,
  }));

  const handleRequestSort = (event, property) => {
    const isAsc = orderBy === property && order === 'asc';
    setOrder(isAsc ? 'desc' : 'asc');
    setOrderBy(property);
  };

  const handleSelectAllClick = (event) => {
    if (event.target.checked) {
      const newSelecteds = rows.map((n) => n.nome);
      setSelected(newSelecteds);
      return;
    }
    setSelected([]);
  };

  const handleClick = (event, name) => {
    const selectedIndex = selected.indexOf(name);
    let newSelected = [];

    if (selectedIndex === -1) {
      newSelected = [...selected, name];
    } else if (selectedIndex === 0) {
      newSelected = selected.slice(1);
    } else if (selectedIndex === selected.length - 1) {
      newSelected = selected.slice(0, -1);
    } else if (selectedIndex > 0) {
      newSelected = [...selected.slice(0, selectedIndex), ...selected.slice(selectedIndex + 1)];
    }

    setSelected(newSelected);
  };

  const handleChangePage = (event, newPage) => setPage(newPage);
  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };
  const handleChangeDense = (event) => setDense(event.target.checked);

  const isSelected = (name) => selected.indexOf(name) !== -1;


  const emptyRows = rowsPerPage - Math.min(rowsPerPage, rows.length - page * rowsPerPage);


  return (
    <div style={{ width: '100%', fontFamily: 'Atkinson Hyperlegible, sans-serif' }}>
      <Paper sx={{ width: '100%s', mb: 2, backgroundColor: '#FFBC1C', borderRadius: '20px' }}>
        <EnhancedTableToolbar numSelected={selected.length} />
        <TableContainer>
          <Table sx={{ minWidth: 750 }} size={dense ? 'small' : 'medium'}>
            <EnhancedTableHead numSelected={selected.length} order={order} orderBy={orderBy} onSelectAllClick={handleSelectAllClick} onRequestSort={handleRequestSort} rowCount={rows.length} />
            <TableBody sx={{ backgroundColor: '#FFF4E6' }}>
              {stableSort(rows, getComparator(order, orderBy))
                .slice(page * rowsPerPage, page * rowsPerPage + rowsPerPage)
                .map((row, index) => {
                  const isItemSelected = isSelected(row.nome);
                  const labelId = `enhanced-table-checkbox-${index}`;

                  return (
                    <TableRow
                      hover
                      onClick={(event) => handleClick(event, row.nome)}
                      role="checkbox"
                      aria-checked={isItemSelected}
                      tabIndex={-1}
                      key={row.nome}
                      selected={isItemSelected}
                    >
                      <TableCell padding="checkbox">
                        <Checkbox
                          checked={isItemSelected}
                          inputProps={{ 'aria-labelledby': labelId }}
                        />
                      </TableCell>
                      <TableCell component="th" id={labelId} scope="row" padding="none">
                        {row.nome}
                      </TableCell>
                      <TableCell align="left">{row.unidade}</TableCell>
                      <TableCell align="right">{row.estoqueAtual}</TableCell>
                      <TableCell align="right">{row.estoqueMinimo}</TableCell>
                      <TableCell align="right">{row.estoqueMaximo}</TableCell>
                      <TableCell align="right">{row.leadTime}</TableCell>
                      <TableCell align="right">{row.pontoPedido}</TableCell>
                    </TableRow>
                  );
                })}
              {emptyRows > 0 && (
                <TableRow style={{ height: (dense ? 33 : 53) * emptyRows }}>
                  <TableCell colSpan={8} />
                </TableRow>
              )}
            </TableBody>

          </Table>
        </TableContainer>
        <div className={styles.footerTabela}>
          <FormControlLabel control={<Switch checked={dense} onChange={handleChangeDense} />} label="Visualização compacta" />
          <div className={styles.paginacao}>
            <TablePagination labelRowsPerPage="Linhas por página" rowsPerPageOptions={[5, 10, 25, 35]} component="label" count={rows.length} rowsPerPage={rowsPerPage} page={page} onPageChange={handleChangePage} onRowsPerPageChange={handleChangeRowsPerPage} />
          </div>
          <BotaoAdicionar onClick={abrirModalIngrediente} />
          <CadastroIngrediente isOpen={modalIngredienteAberto} onClose={fecharModalIngrediente} />
        </div>
      </Paper>
    </div>
  );
}
