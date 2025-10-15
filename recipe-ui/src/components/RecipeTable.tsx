import {
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  LinearProgress,
  Pagination,
} from "@mui/material";

type Props = {
  rows: any[];
  loading: boolean;
  page: number;
  limit: number;
  total: number;
  onPageChange: (p: number) => void;
  onRowClick: (row: any) => void;
};

export default function RecipeTable({
  rows,
  loading,
  page,
  limit,
  total,
  onPageChange,
  onRowClick,
}: Props) {
  const totalPages = Math.max(1, Math.ceil(total / limit));
  return (
    <Paper>
      {loading && <LinearProgress />}
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>Title</TableCell>
              <TableCell>Cuisine</TableCell>
              <TableCell>Rating</TableCell>
              <TableCell>Total Time</TableCell>
              <TableCell>Serves</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {rows.length === 0 && (
              <TableRow>
                <TableCell colSpan={5}>No Results Found</TableCell>
              </TableRow>
            )}
            {rows.map((r) => (
              <TableRow
                key={r.id}
                hover
                sx={{ cursor: "pointer" }}
                onClick={() => onRowClick(r)}
              >
                <TableCell>{(r.title || "").slice(0, 60)}</TableCell>
                <TableCell>{r.cuisine || "-"}</TableCell>
                <TableCell>
                  {r.rating != null ? "★ " + r.rating.toFixed(1) : "-"}
                </TableCell>
                <TableCell>{r.total_time ?? "-"}</TableCell>
                <TableCell>{r.serves || "-"}</TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>
      <Pagination
        sx={{ p: 2 }}
        page={page}
        count={totalPages}
        onChange={(_, p) => onPageChange(p)}
      />
    </Paper>
  );
}
