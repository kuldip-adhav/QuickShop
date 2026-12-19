package com.example.ecommerceapp.fragments;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.example.ecommerceapp.R;
import com.example.ecommerceapp.activities.ShowAllActivity;
import com.example.ecommerceapp.adapters.CategoryAdapter;
import com.example.ecommerceapp.adapters.NewProductsAdapter;
import com.example.ecommerceapp.adapters.PopularProductsAdapter;
import com.example.ecommerceapp.adapters.SearchSuggestionAdapter;
import com.example.ecommerceapp.models.CategoryModel;
import com.example.ecommerceapp.models.NewProductsModel;
import com.example.ecommerceapp.models.PopularProductsModel;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class HomeFragment extends Fragment implements SearchSuggestionAdapter.OnSuggestionClickListener {

    private TextView catShowAll, newProductShowAll, popularShowAll, noProductsFound, recentSearchesTitle;
    private EditText searchBox;
    private ImageView clearSearch;
    private RecyclerView catRecyclerview, newProductRecyclerview, popularRecyclerview, searchResultsRec, suggestionsRec;
    private NestedScrollView homeScrollView;
    private LinearLayout searchOverlay;
    private ProgressDialog progressDialog;

    private CategoryAdapter categoryAdapter;
    private List<CategoryModel> categoryModelList;
    private NewProductsAdapter newProductsAdapter;
    private List<NewProductsModel> newProductsModelList;
    private PopularProductsAdapter popularProductsAdapter;
    private List<PopularProductsModel> popularProductsModelList;
    
    private PopularProductsAdapter searchResultsAdapter;
    private List<PopularProductsModel> searchResultsList;
    private List<PopularProductsModel> masterProductList;

    private SearchSuggestionAdapter suggestionAdapter;
    private List<String> suggestionList;

    private FirebaseFirestore db;
    private boolean isSearchActive = false;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "QuickShopPrefs";
    private static final String RECENT_SEARCHES_KEY = "recent_searches";

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);
        db = FirebaseFirestore.getInstance();
        sharedPreferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        initViews(root);
        setupClickListeners();
        setupImageSlider(root);
        showLoadingDialog();
        initializeRecyclerViews();
        fetchData();
        setupSearch();
        setupBackButton();

        return root;
    }

    private void initViews(View root) {
        progressDialog = new ProgressDialog(getActivity());
        catRecyclerview = root.findViewById(R.id.rec_category);
        newProductRecyclerview = root.findViewById(R.id.new_product_rec);
        popularRecyclerview = root.findViewById(R.id.popular_rec);
        searchResultsRec = root.findViewById(R.id.search_results_rec);
        suggestionsRec = root.findViewById(R.id.suggestions_rec);
        
        catShowAll = root.findViewById(R.id.category_see_all);
        popularShowAll = root.findViewById(R.id.popular_see_all);
        newProductShowAll = root.findViewById(R.id.newProducts_see_all);
        
        searchBox = root.findViewById(R.id.search_box);
        clearSearch = root.findViewById(R.id.clear_search);
        noProductsFound = root.findViewById(R.id.no_products_found);
        recentSearchesTitle = root.findViewById(R.id.recent_searches_title);
        
        homeScrollView = root.findViewById(R.id.home_scroll_view);
        searchOverlay = root.findViewById(R.id.search_overlay);
    }

    private void setupClickListeners() {
        catShowAll.setOnClickListener(v -> startActivity(new Intent(getContext(), ShowAllActivity.class)));
        newProductShowAll.setOnClickListener(v -> startActivity(new Intent(getContext(), ShowAllActivity.class)));
        popularShowAll.setOnClickListener(v -> startActivity(new Intent(getContext(), ShowAllActivity.class)));
        
        clearSearch.setOnClickListener(v -> {
            searchBox.setText("");
            showRecentSearches();
        });

        searchBox.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                enterSearchMode();
                if (searchBox.getText().toString().isEmpty()) {
                    showRecentSearches();
                }
            }
        });
    }

    private void setupImageSlider(View root) {
        ImageSlider imageSlider = root.findViewById(R.id.image_slider);
        List<SlideModel> slideModels = new ArrayList<>();
        slideModels.add(new SlideModel(R.drawable.banner1, "Discount On Shoes Item", ScaleTypes.CENTER_CROP));
        slideModels.add(new SlideModel(R.drawable.banner2, "Discount On Perfume", ScaleTypes.CENTER_CROP));
        slideModels.add(new SlideModel(R.drawable.banner3, "70% OFF", ScaleTypes.CENTER_CROP));
        imageSlider.setImageList(slideModels);
    }

    private void showLoadingDialog() {
        homeScrollView.setVisibility(View.GONE);
        progressDialog.setTitle("Welcome To QuickShop...");
        progressDialog.setMessage("Loading products...");
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
    }

    private void initializeRecyclerViews() {
        catRecyclerview.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.HORIZONTAL, false));
        categoryModelList = new ArrayList<>();
        categoryAdapter = new CategoryAdapter(getContext(), categoryModelList);
        catRecyclerview.setAdapter(categoryAdapter);

        newProductRecyclerview.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.HORIZONTAL, false));
        newProductsModelList = new ArrayList<>();
        newProductsAdapter = new NewProductsAdapter(getContext(), newProductsModelList);
        newProductRecyclerview.setAdapter(newProductsAdapter);

        popularRecyclerview.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        popularProductsModelList = new ArrayList<>();
        masterProductList = new ArrayList<>();
        popularProductsAdapter = new PopularProductsAdapter(getContext(), popularProductsModelList);
        popularRecyclerview.setAdapter(popularProductsAdapter);

        // Search Results
        searchResultsRec.setLayoutManager(new GridLayoutManager(getActivity(), 2));
        searchResultsList = new ArrayList<>();
        searchResultsAdapter = new PopularProductsAdapter(getContext(), searchResultsList);
        searchResultsRec.setAdapter(searchResultsAdapter);

        // Suggestions / Recent Searches
        suggestionsRec.setLayoutManager(new LinearLayoutManager(getActivity()));
        suggestionList = new ArrayList<>();
        suggestionAdapter = new SearchSuggestionAdapter(suggestionList, true, this);
        suggestionsRec.setAdapter(suggestionAdapter);
    }

    private void fetchData() {
        fetchCategories();
        fetchNewProducts();
        fetchAllProducts();
    }

    private void fetchCategories() {
        db.collection("Category")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            categoryModelList.add(document.toObject(CategoryModel.class));
                        }
                        categoryAdapter.notifyDataSetChanged();
                        homeScrollView.setVisibility(View.VISIBLE);
                        progressDialog.dismiss();
                    }
                });
    }

    private void fetchNewProducts() {
        db.collection("NewProducts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            newProductsModelList.add(document.toObject(NewProductsModel.class));
                        }
                        newProductsAdapter.notifyDataSetChanged();
                    }
                });
    }

    private void fetchAllProducts() {
        db.collection("AllProducts")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        masterProductList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            masterProductList.add(document.toObject(PopularProductsModel.class));
                        }
                        popularProductsModelList.addAll(masterProductList);
                        popularProductsAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getActivity(), "Check your internet connection", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupSearch() {
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() > 0) {
                    clearSearch.setVisibility(View.VISIBLE);
                    updateSuggestions(query);
                    filterProducts(query);
                } else {
                    clearSearch.setVisibility(View.GONE);
                    showRecentSearches();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Smart Ranking Algorithm Implementation
     */
    private void filterProducts(String query) {
        if (masterProductList.isEmpty()) return;

        searchResultsList.clear();
        String lowerQuery = query.toLowerCase(Locale.getDefault());

        List<PopularProductsModel> priority1 = new ArrayList<>(); // Exact match
        List<PopularProductsModel> priority2 = new ArrayList<>(); // StartsWith match
        List<PopularProductsModel> priority3 = new ArrayList<>(); // Contains match

        for (PopularProductsModel product : masterProductList) {
            String name = product.getName().toLowerCase(Locale.getDefault());
            if (name.equals(lowerQuery)) {
                priority1.add(product);
            } else if (name.startsWith(lowerQuery)) {
                priority2.add(product);
            } else if (name.contains(lowerQuery)) {
                priority3.add(product);
            }
        }

        searchResultsList.addAll(priority1);
        searchResultsList.addAll(priority2);
        searchResultsList.addAll(priority3);

        if (searchResultsList.isEmpty()) {
            noProductsFound.setVisibility(View.VISIBLE);
            searchResultsRec.setVisibility(View.GONE);
        } else {
            noProductsFound.setVisibility(View.GONE);
            searchResultsRec.setVisibility(View.VISIBLE);
            suggestionsRec.setVisibility(View.GONE);
            recentSearchesTitle.setVisibility(View.GONE);
        }
        searchResultsAdapter.notifyDataSetChanged();

        // Save analytics for searches longer than 2 chars
        if (query.length() > 2) {
            saveSearchAnalytics(query, searchResultsList.size());
        }
    }

    private void updateSuggestions(String query) {
        suggestionList.clear();
        String lowerQuery = query.toLowerCase(Locale.getDefault());
        
        Set<String> uniqueSuggestions = new LinkedHashSet<>();
        for (PopularProductsModel product : masterProductList) {
            if (product.getName().toLowerCase().contains(lowerQuery)) {
                uniqueSuggestions.add(product.getName());
                if (uniqueSuggestions.size() >= 5) break;
            }
        }
        
        suggestionList.addAll(uniqueSuggestions);
        suggestionAdapter = new SearchSuggestionAdapter(suggestionList, false, this);
        suggestionsRec.setAdapter(suggestionAdapter);
        suggestionsRec.setVisibility(View.VISIBLE);
        recentSearchesTitle.setVisibility(View.GONE);
        searchResultsRec.setVisibility(View.GONE);
    }

    private void showRecentSearches() {
        suggestionList.clear();
        Set<String> recentSet = sharedPreferences.getStringSet(RECENT_SEARCHES_KEY, new LinkedHashSet<>());
        List<String> sortedRecent = new ArrayList<>(recentSet);
        Collections.reverse(sortedRecent);
        
        suggestionList.addAll(sortedRecent);
        suggestionAdapter = new SearchSuggestionAdapter(suggestionList, true, this);
        suggestionsRec.setAdapter(suggestionAdapter);
        
        suggestionsRec.setVisibility(suggestionList.isEmpty() ? View.GONE : View.VISIBLE);
        recentSearchesTitle.setVisibility(suggestionList.isEmpty() ? View.GONE : View.VISIBLE);
        searchResultsRec.setVisibility(View.GONE);
        noProductsFound.setVisibility(View.GONE);
    }

    private void saveSearchToRecent(String query) {
        Set<String> recentSet = new LinkedHashSet<>(sharedPreferences.getStringSet(RECENT_SEARCHES_KEY, new LinkedHashSet<>()));
        recentSet.remove(query);
        recentSet.add(query);
        
        // Keep only last 5
        List<String> list = new ArrayList<>(recentSet);
        if (list.size() > 5) {
            list = list.subList(list.size() - 5, list.size());
        }
        
        sharedPreferences.edit().putStringSet(RECENT_SEARCHES_KEY, new LinkedHashSet<>(list)).apply();
    }

    private void saveSearchAnalytics(String keyword, int count) {
        Map<String, Object> data = new HashMap<>();
        data.put("keyword", keyword);
        data.put("timestamp", FieldValue.serverTimestamp());
        data.put("resultCount", count);

        db.collection("SearchAnalytics").add(data);
    }

    @Override
    public void onSuggestionClick(String query) {
        searchBox.setText(query);
        searchBox.setSelection(query.length());
        saveSearchToRecent(query);
        filterProducts(query);
        hideKeyboard();
    }

    private void enterSearchMode() {
        isSearchActive = true;
        homeScrollView.setVisibility(View.GONE);
        searchOverlay.setVisibility(View.VISIBLE);
    }

    private void exitSearchMode() {
        isSearchActive = false;
        searchBox.setText("");
        searchOverlay.setVisibility(View.GONE);
        homeScrollView.setVisibility(View.VISIBLE);
        searchBox.clearFocus();
        hideKeyboard();
    }

    private void setupBackButton() {
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (isSearchActive) {
                    exitSearchMode();
                } else {
                    setEnabled(false);
                    requireActivity().onBackPressed();
                }
            }
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(searchBox.getWindowToken(), 0);
        }
    }
}
