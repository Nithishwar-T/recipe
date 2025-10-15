import {
  Container,
  Box,
  Typography,
  Stack,
  TextField,
  MenuItem,
  Button,
  Paper,
} from "@mui/material";
import { useEffect, useMemo, useState } from "react";
import axios from "axios";
import RecipeTable from "./components/RecipeTable";
import RecipeDrawer from "./components/RecipeDrawer";

type Recipe = {
  id: number;
  title: string;
  cuisine: string | null;
  rating: number | null;
  prep_time: number | null;
  cook_time: number | null;
  total_time: number | null;
  description: string | null;
  nutrients: Record<string, unknown> | null;
  serves: string | null;
};

export default function App() {
  const [page, setPage] = useState(1);
  const [limit, setLimit] = useState(15);
  const [total, setTotal] = useState(0);
  const [rows, setRows] = useState<Recipe[]>([]);
  const [loading, setLoading] = useState(false);

  const [title, setTitle] = useState("");
  const [cuisine, setCuisine] = useState("");
  const [rating, setRating] = useState("");
  const [totalTime, setTotalTime] = useState("");

  const [selected, setSelected] = useState<Recipe | null>(null);

  const limits = useMemo(() => [15, 25, 50], []);

  useEffect(() => {
    const fetchPage = async () => {
      setLoading(true);
      try {
        const res = await axios.get("/api/recipes", {
          params: { page, limit },
        });
        setRows(res.data.data);
        setTotal(res.data.total);
      } finally {
        setLoading(false);
      }
    };
    fetchPage();
  }, [page, limit]);

  const onSearch = async () => {
    setLoading(true);
    try {
      const params: Record<string, string> = {};
      if (title) params.title = title;
      if (cuisine) params.cuisine = cuisine;
      if (rating) params.rating = rating;
      if (totalTime) params.total_time = totalTime;
      const res = await axios.get("/api/recipes/search", { params });
      setRows(res.data);
      setTotal(res.data.length);
      setPage(1);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Typography variant="h4" gutterBottom>
        Recipes
      </Typography>
      <Paper sx={{ p: 2, mb: 2 }}>
        <Stack
          direction={{ xs: "column", sm: "row" }}
          spacing={2}
          alignItems="center"
        >
          <TextField
            label="Title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            size="small"
          />
          <TextField
            label="Cuisine"
            value={cuisine}
            onChange={(e) => setCuisine(e.target.value)}
            size="small"
          />
          <TextField
            label="Rating (e.g., >=4.5)"
            value={rating}
            onChange={(e) => setRating(e.target.value)}
            size="small"
          />
          <TextField
            label="Total Time (e.g., <=60)"
            value={totalTime}
            onChange={(e) => setTotalTime(e.target.value)}
            size="small"
          />
          <Button variant="contained" onClick={onSearch}>
            Search
          </Button>
        </Stack>
      </Paper>
      <Box>
        <Stack direction="row" spacing={2} alignItems="center" sx={{ mb: 1 }}>
          <TextField
            select
            label="Rows"
            value={limit}
            onChange={(e) => setLimit(Number(e.target.value))}
            size="small"
            sx={{ width: 120 }}
          >
            {limits.map((l) => (
              <MenuItem key={l} value={l}>
                {l}
              </MenuItem>
            ))}
          </TextField>
          <Typography variant="body2">Total: {total}</Typography>
        </Stack>
        <RecipeTable
          rows={rows}
          loading={loading}
          page={page}
          limit={limit}
          total={total}
          onPageChange={setPage}
          onRowClick={setSelected}
        />
      </Box>
      <RecipeDrawer recipe={selected} onClose={() => setSelected(null)} />
    </Container>
  );
}
