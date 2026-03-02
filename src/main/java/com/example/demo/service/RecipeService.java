package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.RecipeDTO;
import com.example.demo.dto.RecipePageResponse;
import com.example.demo.model.Recipe;
import com.example.demo.repository.RecipeRepository;

import jakarta.persistence.criteria.Expression;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class RecipeService {
	
	private final RecipeRepository recipeRepository;
	
	public RecipeService(RecipeRepository recipeRepository) {
		this.recipeRepository = recipeRepository;
	}
	
	
	private final ObjectMapper objectMapper = new ObjectMapper();
	
	private static final int batchSize = 500;
	
	
	
	public void saveRecipes(MultipartFile file) throws Exception {
		Map<String,RecipeDTO> data = objectMapper.readValue(file.getInputStream(), new TypeReference<Map<String,RecipeDTO>>(){});
		List<Recipe> batch = new ArrayList<>();
		for(RecipeDTO dto : data.values()) {
			Recipe recipe = new Recipe();
			recipe.setTitle(dto.getTitle());
			recipe.setCuisine(dto.getCuisine());
			recipe.setRating(dto.getRating());
			recipe.setPrepTime(dto.getPrepTime());
			recipe.setCookTime(dto.getCookTime());
			recipe.setTotalTime(dto.getTotalTime());
			recipe.setDescription(dto.getDescription());
			recipe.setServes(dto.getServes());
			
			recipe.setIngredients(objectMapper.writeValueAsString(dto.getIngredients()));
			recipe.setInstructions(objectMapper.writeValueAsString(dto.getInstructions()));
			recipe.setNutrients(objectMapper.writeValueAsString(dto.getNutrients()));
			
			batch.add(recipe);
			
			if(batch.size() == batchSize) {
				recipeRepository.saveAll(batch);
				batch.clear();
			}
			
			
		}
		if(!batch.isEmpty()) {
			recipeRepository.saveAll(batch);
		}
	}

	public RecipePageResponse getAllRecipes(int page, int limit) throws Exception {

	    Page<Recipe> recipes = recipeRepository.findAll(
	            PageRequest.of(page, limit, Sort.by(Sort.Direction.DESC, "rating"))
	    );

	    for (Recipe recipe : recipes.getContent()) {
	        recipe.setIngredients(
	            objectMapper.readValue(recipe.getIngredients(), List.class).toString()
	        );
	        recipe.setInstructions(
	            objectMapper.readValue(recipe.getInstructions(), List.class).toString()
	        );
	        recipe.setNutrients(
	            objectMapper.readValue(recipe.getNutrients(), Map.class).toString()
	        );
	    }

	    RecipePageResponse response = new RecipePageResponse();
	    response.setPage(page);
	    response.setLimit(limit);
	    response.setTotal(recipes.getContent().size());
	    response.setData(recipes.getContent());

	    return response;
	}
	
	public List<Recipe> searchRecipes(String title, String cuisine, String ratingExp, String totalTimeExp, String caloriesExp){
		
		Specification<Recipe> spec = Specification.allOf();
		if(title != null && !title.isEmpty()) {
			spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
		}
		if(cuisine != null && !cuisine.isEmpty()) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("cuisine"), cuisine));
		}
		if(ratingExp != null && !ratingExp.isEmpty()) {
			spec = spec.and(BuildNumberSpecification("rating", ratingExp));
		}
		if(totalTimeExp != null && !totalTimeExp.isEmpty()) {
			spec = spec.and(BuildNumberSpecification("totalTime", totalTimeExp));
		}
		if(caloriesExp != null && !caloriesExp.isEmpty()) {
			spec = spec.and((BuildCaloriesSpecification("nutrients", caloriesExp)));
		}
		return recipeRepository.findAll(spec);
	}
	
	private Specification<Recipe> BuildNumberSpecification(String field, String exp){
		return (root, query, cb) -> {
			if(exp.startsWith(">=")) {
				return cb.ge(root.get(field), Double.parseDouble(exp.substring(2)));
			}
			else if(exp.startsWith("<=")) {
				return cb.le(root.get(field), Double.parseDouble(exp.substring(2)));
			}
			else if(exp.startsWith(">")) {
				return cb.gt(root.get(field), Double.parseDouble(exp.substring(1)));
			}
			else if(exp.startsWith("<")) {
				return cb.lt(root.get(field), Double.parseDouble(exp.substring(1)));
			}
			else {
				return cb.equal(root.get(field), Double.parseDouble(exp));
			}
		};
	}
	
	private Specification<Recipe> BuildCaloriesSpecification(String field, String exp){
		String operator;
		Integer value;
		if(exp.startsWith(">=")) {
			operator = ">=";
			value = Integer.parseInt(exp.substring(2).trim());
		}
		else if(exp.startsWith("<=")) {
			operator = "<=";
			value = Integer.parseInt(exp.substring(2).trim());
		}
		else if(exp.startsWith(">")) {
			operator = ">";
			value = Integer.parseInt(exp.substring(1).trim());
		}
		else if(exp.startsWith("<")) {
			operator = "<";
			value = Integer.parseInt(exp.substring(1).trim());
		}
		else {
			operator = "=";
			value = Integer.parseInt(exp.trim());
		}
		
		return (root,query,cb) -> {
			Expression<String> caloriesJson = cb.function(
					"JSON_UNQUOTE",
					String.class,
					cb.function(
							"JSON_EXTRACT",
							String.class,
							root.get(field),
							cb.literal("$.calories")
					)
			);
			
			Expression<String> safeCaloriesJson = cb.coalesce(caloriesJson, "0");
			
			Expression<Integer> caloriesValue = cb.function(
					"REGEXP_REPLACE",
					String.class,
					safeCaloriesJson,
					cb.literal("[^0-9]"),
					cb.literal("")
			).as(Integer.class);
			
			switch(operator) {
				case ">=":
					return cb.ge(caloriesValue, value);
				case "<=":
					return cb.le(caloriesValue, value);
				case ">":
					return cb.gt(caloriesValue, value);
				case "<":
					return cb.lt(caloriesValue, value);
				default:
					return cb.equal(caloriesValue, value);
			}
		};
	}
}
