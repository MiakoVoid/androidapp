package com.example.greenfinance.presentation.profile.view;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.greenfinance.R;
import com.example.greenfinance.common.avatar.AvatarLoader;
import com.example.greenfinance.presentation.auth.view.LoginActivity;
import com.example.greenfinance.data.remote.response.BaseResponse;
import com.example.greenfinance.data.repository.repositoryImpl.AvatarRepository;
import com.example.greenfinance.presentation.profile.viewmodel.ProfileViewModel;

import java.util.Calendar;

@SuppressWarnings("deprecation")
public class ProfileFragment extends Fragment {

    private static final String TAG = "ProfileFragment";
    private static final int REQUEST_PICK_IMAGE = 1001;
    private static final int REQUEST_CAMERA = 1002;
    private static final int PERMISSION_READ_STORAGE = 1003;
    private static final int PERMISSION_CAMERA = 1004;

    private ProfileViewModel viewModel;
    
    private ImageView ivAvatar;
    private ImageView ivEditAvatar;
    private TextView tvNickname;
    private ImageView ivEditNickname;
    private TextView tvUserMeta;
    private TextView btnCategoryMgmt;
    private TextView btnKeywords;
    private TextView tvFirstDay;
    private View loadingIndicatorFirstDay;
    private TextView tvWeekStart;
    private com.google.android.material.switchmaterial.SwitchMaterial switchAutoCategory;
    private com.google.android.material.switchmaterial.SwitchMaterial switchCheckBeforeBilling;
    private TextView btnExpectedExpenseHistory;
    private com.google.android.material.switchmaterial.SwitchMaterial switchAi;
    private View tvAiConfigTitle;
    private View layoutAiConfig;
    private com.google.android.material.textfield.TextInputEditText etAiKey;
    private android.widget.Button btnSaveKey;
    private TextView btnChangePassword;
    private TextView btnDeactivate;
    private android.widget.Button btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // 初始化 ViewModel
        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);
        
        // 初始化视图
        initViews(view);
        
        // 设置观察者
        setupObservers();
        
        // 加载头像
        loadAvatar();
    }
    
    private void initViews(View view) {
        ivAvatar = view.findViewById(R.id.iv_avatar);
        ivEditAvatar = view.findViewById(R.id.iv_edit_avatar);
        tvNickname = view.findViewById(R.id.tv_nickname);
        ivEditNickname = view.findViewById(R.id.iv_edit_nickname);
        tvUserMeta = view.findViewById(R.id.tv_user_meta);
        btnCategoryMgmt = view.findViewById(R.id.btn_category_mgmt);
        btnKeywords = view.findViewById(R.id.btn_keywords);
        tvFirstDay = view.findViewById(R.id.tv_first_day);
        loadingIndicatorFirstDay = view.findViewById(R.id.loading_indicator_first_day);
        tvWeekStart = view.findViewById(R.id.tv_week_start);
        switchAutoCategory = view.findViewById(R.id.switch_auto_category);
        switchCheckBeforeBilling = view.findViewById(R.id.switch_check_before_billing);
        btnExpectedExpenseHistory = view.findViewById(R.id.btn_expected_expense_history);
        switchAi = view.findViewById(R.id.switch_ai);
        tvAiConfigTitle = view.findViewById(R.id.tv_ai_config_title);
        layoutAiConfig = view.findViewById(R.id.layout_ai_config);
        etAiKey = view.findViewById(R.id.et_ai_key);
        btnSaveKey = view.findViewById(R.id.btn_save_key);
        btnChangePassword = view.findViewById(R.id.btn_change_password);
        btnDeactivate = view.findViewById(R.id.btn_deactivate);
        btnLogout = view.findViewById(R.id.btn_logout);
        
        // 自动创建分类开关行点击
        ((android.view.View) switchAutoCategory.getParent()).setOnClickListener(v -> {
            boolean current = viewModel.getAutoCreateCategory().getValue() != null && viewModel.getAutoCreateCategory().getValue();
            viewModel.setAutoCreateCategory(!current);
        });

        // 点击头像或编辑按钮，弹出选择对话框
        View.OnClickListener avatarClickListener = v -> showAvatarPickerDialog();
        ivAvatar.setOnClickListener(avatarClickListener);
        ivEditAvatar.setOnClickListener(avatarClickListener);

        // 编辑昵称
        ivEditNickname.setOnClickListener(v -> showEditNicknameDialog());

        // 分类管理
        btnCategoryMgmt.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.greenfinance.presentation.category.CategoryManagementActivity.class);
            startActivity(intent);
        });

        // 每月起始日
        View layoutFirstDay = (View) tvFirstDay.getParent();
        layoutFirstDay.setOnClickListener(v -> showFirstDayPickerDialog());

        // 每周起始日
        View layoutWeekStart = (View) tvWeekStart.getParent();
        layoutWeekStart.setOnClickListener(v -> showWeekStartPickerDialog());

        // 自动创建分类开关
        switchAutoCategory.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (viewModel.getAutoCreateCategory().getValue() != null && 
                viewModel.getAutoCreateCategory().getValue() != isChecked) {
                viewModel.setAutoCreateCategory(isChecked);
            }
        });

        // 记账前确认开关
        if (switchCheckBeforeBilling != null) {
            ((android.view.View) switchCheckBeforeBilling.getParent()).setOnClickListener(v -> {
                boolean current = viewModel.getCheckBeforeBilling().getValue() != null && viewModel.getCheckBeforeBilling().getValue();
                viewModel.setCheckBeforeBilling(!current);
            });
            
            switchCheckBeforeBilling.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (viewModel.getCheckBeforeBilling().getValue() != null && 
                    viewModel.getCheckBeforeBilling().getValue() != isChecked) {
                    viewModel.setCheckBeforeBilling(isChecked);
                }
            });
        }

        // AI功能开关
        switchAi.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (viewModel.getAiEnabled().getValue() != null && 
                viewModel.getAiEnabled().getValue() != isChecked) {
                viewModel.setAiEnabled(isChecked);
            }
        });

        // 保存AI密钥
        btnSaveKey.setOnClickListener(v -> {
            String key = etAiKey.getText() != null ? etAiKey.getText().toString().trim() : "";
            viewModel.saveAiKey(key);
        });

        // 预计支出历史
        btnExpectedExpenseHistory.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.greenfinance.presentation.expectedexpense.view.ExpectedExpenseHistoryActivity.class);
            startActivity(intent);
        });

        // 分类关键词设置
        btnKeywords.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), com.example.greenfinance.presentation.keyword.view.CategoryKeywordManagementActivity.class);
            startActivity(intent);
        });

        // 修改密码
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        // 注销账号
        btnDeactivate.setOnClickListener(v -> showDeactivateDialog());

        // 退出登录
        btnLogout.setOnClickListener(v -> showLogoutConfirmDialog());
    }
    
    private void setupObservers() {
        viewModel.getAutoCreateCategory().observe(getViewLifecycleOwner(), enabled -> {
            if (switchAutoCategory != null) {
                switchAutoCategory.setChecked(enabled != null && enabled);
            }
        });

        viewModel.getCheckBeforeBilling().observe(getViewLifecycleOwner(), enabled -> {
            if (switchCheckBeforeBilling != null) {
                switchCheckBeforeBilling.setChecked(enabled != null && enabled);
            }
        });

        // 观察昵称
        viewModel.getNickname().observe(getViewLifecycleOwner(), name -> {
            if (name != null) tvNickname.setText(name);
        });

        // 观察用户元数据 (ID, 邮箱等)
        viewModel.getUserMeta().observe(getViewLifecycleOwner(), meta -> {
            if (meta != null) tvUserMeta.setText(meta);
        });

        // 观察每月起始日
        viewModel.getFirstDayOfMonth().observe(getViewLifecycleOwner(), day -> {
            if (day != null) tvFirstDay.setText(day + " 日");
        });

        // 观察每周起始日
        viewModel.getWeekStartDay().observe(getViewLifecycleOwner(), day -> {
            if (day != null) {
                String weekStr = day == Calendar.MONDAY ? "周一" : "周日";
                tvWeekStart.setText(weekStr);
            }
        });

        // 观察AI开关
        viewModel.getAiEnabled().observe(getViewLifecycleOwner(), enabled -> {
            if (enabled != null) {
                if (switchAi.isChecked() != enabled) {
                    switchAi.setChecked(enabled);
                }
                // 如果AI功能关闭，不显示密钥设置
                int visibility = enabled ? View.VISIBLE : View.GONE;
                tvAiConfigTitle.setVisibility(visibility);
                layoutAiConfig.setVisibility(visibility);
            }
        });

        // 观察同步状态
        viewModel.getIsSyncingFirstDay().observe(getViewLifecycleOwner(), isSyncing -> {
            if (isSyncing != null) {
                loadingIndicatorFirstDay.setVisibility(isSyncing ? View.VISIBLE : View.GONE);
                tvFirstDay.setVisibility(isSyncing ? View.INVISIBLE : View.VISIBLE);
            }
        });

        // 观察提示消息
        viewModel.getMessage().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 显示编辑昵称对话框
     */
    private void showEditNicknameDialog() {
        final EditText editText = new EditText(requireContext());
        editText.setText(tvNickname.getText());
        editText.setSelection(editText.getText().length());
        
        // 限制长度和实时处理
        editText.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(20)});
        editText.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(android.text.Editable s) {
                String str = s.toString();
                if (str.contains(" ")) {
                    s.replace(0, s.length(), str.replace(" ", ""));
                }
            }
        });

        new AlertDialog.Builder(requireContext())
                .setTitle("修改昵称")
                .setView(editText)
                .setPositiveButton("保存", (dialog, which) -> {
                    String newName = editText.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        viewModel.updateUsername(newName).observe(getViewLifecycleOwner(), response -> {
                            if (response != null && response.isSuccess()) {
                                Toast.makeText(getContext(), "修改成功", Toast.LENGTH_SHORT).show();
                                viewModel.refreshFromServer();
                            } else {
                                String errorMsg = response != null ? response.getMessage() : "修改失败";
                                Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 显示修改密码对话框
     */
    private void showChangePasswordDialog() {
        android.view.View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText etOldPassword = dialogView.findViewById(R.id.et_old_password);
        EditText etNewPassword = dialogView.findViewById(R.id.et_new_password);
        EditText etConfirmPassword = dialogView.findViewById(R.id.et_confirm_password);

        new AlertDialog.Builder(requireContext())
                .setTitle("修改密码")
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    String oldPwd = etOldPassword.getText().toString().trim();
                    String newPwd = etNewPassword.getText().toString().trim();
                    String confirmPwd = etConfirmPassword.getText().toString().trim();

                    if (oldPwd.isEmpty() || newPwd.isEmpty()) {
                        Toast.makeText(getContext(), "密码不能为空", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!newPwd.equals(confirmPwd)) {
                        Toast.makeText(getContext(), "两次输入的新密码不一致", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    viewModel.changePassword(oldPwd, newPwd).observe(getViewLifecycleOwner(), result -> {
                        if (result.isSuccess()) {
                            Toast.makeText(getContext(), "密码修改成功，请重新登录", Toast.LENGTH_SHORT).show();
                            performLogout();
                        } else {
                            Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 显示注销账号对话框
     */
    private void showDeactivateDialog() {
        final EditText etPassword = new EditText(requireContext());
        etPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etPassword.setHint("请输入密码以确认注销");

        new AlertDialog.Builder(requireContext())
                .setTitle("注销账号")
                .setMessage("注销后您的所有数据将被永久删除且无法恢复，请谨慎操作！")
                .setView(etPassword)
                .setPositiveButton("确认注销", (dialog, which) -> {
                    String pwd = etPassword.getText().toString().trim();
                    if (pwd.isEmpty()) {
                        Toast.makeText(getContext(), "请输入密码", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    viewModel.deactivate(pwd).observe(getViewLifecycleOwner(), result -> {
                        if (result.isSuccess()) {
                            Toast.makeText(getContext(), "账号已注销", Toast.LENGTH_SHORT).show();
                            performLogout();
                        } else {
                            Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 显示退出登录确认对话框
     */
    private void showLogoutConfirmDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("退出登录")
                .setMessage("确定要退出当前账号吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    viewModel.logout().observe(getViewLifecycleOwner(), success -> {
                        if (success) {
                            performLogout();
                        }
                    });
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /**
     * 执行本地登出跳转
     */
    private void performLogout() {
        // 清除本地存储的凭据
        com.example.greenfinance.common.util.SecurePreferences.clearCredentials();
        
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    /**
     * 显示每月起始日选择器
     */
    private void showFirstDayPickerDialog() {
        final String[] days = new String[28];
        for (int i = 1; i <= 28; i++) {
            days[i - 1] = i + " 日";
        }

        int currentDay = viewModel.getFirstDayOfMonth().getValue() != null ? viewModel.getFirstDayOfMonth().getValue() : 1;
        int initialSelection = Math.max(0, Math.min(27, currentDay - 1));

        new AlertDialog.Builder(requireContext())
                .setTitle("选择每月账单起始日")
                .setSingleChoiceItems(days, initialSelection, (dialog, which) -> {
                    viewModel.setFirstDayOfMonth(which + 1);
                    dialog.dismiss();
                })
                .show();
    }

    /**
     * 显示每周起始日选择器
     */
    private void showWeekStartPickerDialog() {
        final String[] options = {"周一", "周日"};
        int currentDay = viewModel.getWeekStartDay().getValue() != null ? viewModel.getWeekStartDay().getValue() : Calendar.MONDAY;
        int initialSelection = (currentDay == Calendar.MONDAY) ? 0 : 1;

        new AlertDialog.Builder(requireContext())
                .setTitle("选择每周起始日")
                .setSingleChoiceItems(options, initialSelection, (dialog, which) -> {
                    int selectedDay = (which == 0) ? Calendar.MONDAY : Calendar.SUNDAY;
                    viewModel.setWeekStartDay(selectedDay);
                    dialog.dismiss();
                })
                .show();
    }
    
    /**
     * 加载当前用户头像
     */
    private void loadAvatar() {
        if (getContext() != null) {
            AvatarLoader.loadAvatar(getContext(), ivAvatar);
        }
    }
    
    /**
     * 显示头像选择对话框
     */
    private void showAvatarPickerDialog() {
        String[] options = {"拍照", "从相册选择"};
        new AlertDialog.Builder(requireContext())
                .setTitle("更换头像")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // 拍照
                            checkCameraPermissionAndTakePicture();
                            break;
                        case 1: // 从相册选择
                            pickImageFromGallery();
                            break;
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    /**
     * 从相册选择图片
     */
    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }
    
    /**
     * 检查相机权限并拍照
     */
    private void checkCameraPermissionAndTakePicture() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                takePicture();
            } else {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA);
            }
        } else {
            takePicture();
        }
    }
    
    /**
     * 拍照
     */
    private void takePicture() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivityForResult(intent, REQUEST_CAMERA);
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                takePicture();
            } else {
                Toast.makeText(getContext(), "需要相机权限才能拍照", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = null;
            
            switch (requestCode) {
                case REQUEST_PICK_IMAGE:
                    imageUri = data.getData();
                    break;
                case REQUEST_CAMERA:
                    if (data.hasExtra("data")) {
                        // 从缩略图获取（如果需要完整图片，需要使用 FileProvider）
                        // 这里简化处理，使用缩略图
                        Toast.makeText(getContext(), "拍照功能需要使用 FileProvider，请先使用相册选择", Toast.LENGTH_LONG).show();
                        return;
                    }
                    break;
            }
            
            if (imageUri != null) {
                uploadAvatar(imageUri);
            }
        }
    }
    
    /**
     * 上传头像
     */
    private void uploadAvatar(Uri imageUri) {

        if (getContext() == null) {
            return;
        }

        // 1. 校验格式和大小 (jpg, png, jpeg, <= 2MB)
        String mimeType = getContext().getContentResolver().getType(imageUri);
        if (mimeType == null || (!mimeType.equals("image/jpeg") && !mimeType.equals("image/png") && !mimeType.equals("image/jpg"))) {
             Toast.makeText(getContext(), "仅支持 jpg, png, jpeg 格式", Toast.LENGTH_SHORT).show();
             return;
        }

        try {
            android.content.res.AssetFileDescriptor fd = getContext().getContentResolver().openAssetFileDescriptor(imageUri, "r");
            if (fd != null && fd.getLength() > 2 * 1024 * 1024) {
                Toast.makeText(getContext(), "图片大小不能超过 2MB", Toast.LENGTH_SHORT).show();
                fd.close();
                return;
            }
            if (fd != null) fd.close();
        } catch (Exception ignored) {}
        
        // 2. 禁用交互防止重复提交
        ivAvatar.setEnabled(false);
        ivEditAvatar.setEnabled(false);

        // 显示加载提示
        Toast.makeText(getContext(), "正在更新头像...", Toast.LENGTH_SHORT).show();
        
        // 使用 ViewModel 上传头像
        viewModel.uploadAvatar(imageUri)
                .observe(getViewLifecycleOwner(), response -> {
                    ivAvatar.setEnabled(true);
                    ivEditAvatar.setEnabled(true);
                    
                    if (response != null && response.isSuccess()) {
                        Toast.makeText(getContext(), "头像更新成功", Toast.LENGTH_SHORT).show();
                        
                        // 3. 立即展示本地预览
                        if (response.getData() != null && response.getData().localAbsolutePath != null) {
                             ivAvatar.setImageURI(Uri.fromFile(new java.io.File(response.getData().localAbsolutePath)));
                        } else {
                             loadAvatar();
                        }
                        
                        // 4. 刷新数据
                        viewModel.refreshFromServer();
                    } else {
                        String errorMsg = response != null ? response.getMessage() : "头像更新失败";
                        Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
                    }
                });
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}