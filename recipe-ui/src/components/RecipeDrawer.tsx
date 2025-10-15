import {
  Drawer,
  Box,
  Typography,
  Divider,
  Stack,
  Table,
  TableBody,
  TableRow,
  TableCell,
} from "@mui/material";

type Props = {
  recipe: any | null;
  onClose: () => void;
};

export default function RecipeDrawer({ recipe, onClose }: Props) {
  return (
    <Drawer anchor="right" open={!!recipe} onClose={onClose}>
      <Box sx={{ width: { xs: 350, sm: 480 }, p: 2 }}>
        <Typography variant="h6">{recipe?.title}</Typography>
        <Typography variant="body2" color="text.secondary">
          {recipe?.cuisine}
        </Typography>
        <Divider sx={{ my: 2 }} />
        <Typography variant="subtitle1">Description</Typography>
        <Typography variant="body2" sx={{ whiteSpace: "pre-wrap" }}>
          {recipe?.description || "-"}
        </Typography>
        <Divider sx={{ my: 2 }} />
        <Typography variant="subtitle1">Time</Typography>
        <Stack direction="row" spacing={2}>
          <Typography variant="body2">
            Total: {recipe?.total_time ?? "-"}
          </Typography>
          <Typography variant="body2">
            Prep: {recipe?.prep_time ?? "-"}
          </Typography>
          <Typography variant="body2">
            Cook: {recipe?.cook_time ?? "-"}
          </Typography>
        </Stack>
        <Divider sx={{ my: 2 }} />
        <Typography variant="subtitle1">Nutrients</Typography>
        <Table size="small">
          <TableBody>
            {recipe?.nutrients ? (
              Object.entries(recipe.nutrients).map(([k, v]) => (
                <TableRow key={k}>
                  <TableCell>{k}</TableCell>
                  <TableCell>{String(v)}</TableCell>
                </TableRow>
              ))
            ) : (
              <TableRow>
                <TableCell colSpan={2}>No nutrient data</TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </Box>
    </Drawer>
  );
}
