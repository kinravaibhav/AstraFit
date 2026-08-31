package com.yc.nadalsdkdemo.watchface;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.widget.Button;
import android.widget.TextView;

import com.yc.nadalsdkdemo.R;


public class CustomSetHeadDialog extends Dialog {

    public CustomSetHeadDialog(Context context) {
        super(context);
    }

    public CustomSetHeadDialog(Context context, int theme) {
        super(context, theme);
    }

    public static class Builder {
        private Context context;
        //		private TextView tv_title;
//		private TextView tv_message;
//		private TextView tv_message2;
//		private String message;
        private String positiveButtonText;
        private String albumonButtonText;
        private String photoButtonText;
        private OnClickListener positiveButtonClickListener;
        private OnClickListener albumonClickListener;
        private OnClickListener photoClickListener;

        //		private OnItemClickListener mOnItemClickListener;
        public Builder(Context context/*,OnItemClickListener onItemClickListener */) {
            this.context = context;

//			this.mOnItemClickListener = onItemClickListener;
        }

//		public Builder setMessage(String message) {
//			this.message = message;
//			return this;
//		}
//
//		public Builder setMessage(int message) {
//			this.message = (String) context.getText(message);
//			return this;
//		}

        public Builder setPositiveButton(int positiveButtonText,
                                         OnClickListener listener) {
            this.positiveButtonText = (String) context
                    .getText(positiveButtonText);
            this.positiveButtonClickListener = listener;
            return this;
        }

        public Builder setPositiveButton(String positiveButtonText,
                                         OnClickListener listener) {
            this.positiveButtonText = positiveButtonText;
            this.positiveButtonClickListener = listener;
            return this;
        }

        public Builder setPhotoButton(String positiveButtonText,
                                      OnClickListener listener) {
            this.photoButtonText = positiveButtonText;
            this.photoClickListener = listener;
            return this;
        }

        public Builder setAlbumonButton(String positiveButtonText,
                                        OnClickListener listener) {
            this.albumonButtonText = positiveButtonText;
            this.albumonClickListener = listener;
            return this;
        }

        CustomSetHeadDialog dialog;

        public CustomSetHeadDialog create() {
            LayoutInflater inflater = (LayoutInflater) context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            dialog = new CustomSetHeadDialog(context,
                    R.style.shareDialog);
            View layout = inflater.inflate(
                    R.layout.custom_set_head_dialog, null);
            dialog.addContentView(layout, new LayoutParams(
                    LayoutParams.FILL_PARENT, LayoutParams.WRAP_CONTENT));
//			tv_title= layout.findViewById(R.id.title) ;
//			tv_message= layout.findViewById(R.id.message) ;

            if (positiveButtonText != null) {
                ((Button) layout.findViewById(R.id.ok))
                        .setText(positiveButtonText);
                if (positiveButtonClickListener != null) {
                    ((Button) layout.findViewById(R.id.ok))
                            .setOnClickListener(new View.OnClickListener() {
                                public void onClick(View v) {
                                    positiveButtonClickListener.onClick(dialog,
                                            DialogInterface.BUTTON_POSITIVE);
                                }
                            });
                }
            } else {
                layout.findViewById(R.id.ok).setVisibility(View.GONE);
            }
            if (albumonButtonText != null) {
                ((TextView) layout.findViewById(R.id.albumon))
                        .setText(albumonButtonText);
                if (albumonClickListener != null) {
                    (layout.findViewById(R.id.albumon))
                            .setOnClickListener(new View.OnClickListener() {
                                public void onClick(View v) {
                                    albumonClickListener.onClick(dialog,
                                            DialogInterface.BUTTON_POSITIVE);
                                }
                            });
                }
            } else {
                layout.findViewById(R.id.albumon).setVisibility(View.GONE);
            }
            if (photoButtonText != null) {
                ((TextView) layout.findViewById(R.id.photo))
                        .setText(photoButtonText);
                if (photoClickListener != null) {
                    (layout.findViewById(R.id.photo))
                            .setOnClickListener(new View.OnClickListener() {
                                public void onClick(View v) {
                                    photoClickListener.onClick(dialog,
                                            DialogInterface.BUTTON_POSITIVE);
                                }
                            });
                }
            } else {
                layout.findViewById(R.id.photo).setVisibility(View.GONE);
            }

//			if (message != null) {
//				( layout.findViewById(R.id.message)).setText(message);
//			}

            dialog.setCanceledOnTouchOutside(false);
            dialog.setCancelable(false);
            dialog.setContentView(layout);
            return dialog;
        }

        public boolean isShowing() {
            return dialog.isShowing();
        }

    }

}
